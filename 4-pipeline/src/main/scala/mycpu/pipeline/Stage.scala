// SPDX-License-Identifier: MIT
// MyCPU is freely redistributable under the MIT License. See the file
// "LICENSE" for information on usage and redistribution of this file.

package mycpu.pipeline

import chisel3._
import mycpu.csrtrap.HpmEvents

/** What a stage register holds: an instruction (`valid`, with `bits`), or a bubble. A bubble
  * carries `bubble`, the hpm event that a cycle counts when this bubble is in the commit stage
  * (MEM) and nothing retires (`HpmEvents`: divider busy, load-use stall, flush bubble, I-side wait
  * or other), so every lost cycle is charged to the reason the bubble was made for (T3-04,
  * BEN-04). With `valid`, `bubble` means nothing.
  * Slot = data construction that pipeline reg save data
  * valid (1 bit) = is instr usable?
  * bubble (4 bits) = the reason that instr doesnt valid
  * bits (T) = data inst in that stage and sending data btw the stage
  * gen  = determine the data type to store
  * Bubble = the gap in pipeline that no valided inst to process
  *           there's no need to be 'nop'
  */
class Slot[T <: Data](gen: T) extends Bundle {
  val valid  = Bool()   // is data in stage == useable intsr?
  val bubble = UInt(Stage.eventBits.W) // the reason that instr doesnt valid
  val bits   = gen // data inst in that stage and sending data btw the stage
}

object Slot {

  /** A slot of `bits`: an instruction if `valid`, else a bubble made for event `bubble`. */
  def apply[T <: Data](valid: Bool, bits: T, bubble: UInt): Slot[T] = {
    val s = Wire(new Slot(chiselTypeOf(bits)))
    s.valid  := valid
    s.bubble := bubble
    s.bits   := bits
    s
  }
}

/** The stage registers of the pipeline (T4-01), the bootcamp's `riscv.Stage` (5.6) with a bubble
  * that says why it is one.
  */
object Stage {

  /** The width of an hpm event ID in a [[Slot]]. */
  val eventBits: Int = 4

  /** The event of the bubbles in the registers after reset: the pipeline fills ("other"). */
  def resetEvent: UInt = HpmEvents.Other.U(eventBits.W)

  /** The event of a bubble that a flush made.  cancel inst in in stage*/
  def flushEvent: UInt = HpmEvents.FlushBubble.U(eventBits.W)

  /** A stage register that takes `next` at a clock edge with `enable`, or a bubble of
    * [[flushEvent]] at a clock edge with `flush`, and otherwise holds what it has. It starts as a
    * bubble of [[resetEvent]], with `bits` 0.
    * valid = is data in stage = useable instr?
    * enable = is it allow reg get new data?
    * flush = cancel inst in the stage
    * eg.
      * Normal = get new inst
      * Stall = collect old inst
      * Flush = cancel int that shouldn't continue work
    * when enable & flush happend in the same time
    * we have to read contract of the problem for check which one have more priority
    *
    * next = new data that access to reg
    * enable = allow to get the new data
    * flush = command to cancel inst
    */
  def apply[T <: Data](next: Slot[T], enable: Bool, flush: Bool): Slot[T] = {
    val empty = Wire(chiselTypeOf(next)) // chiselTypeOf(next) = create the same as the data type as nexy
    empty        := 0.U.asTypeOf(empty) // 0.U.asTypeOf(empty) = default every field as 0
    empty.bubble := resetEvent // empty.bubble := resetEvent == specify that Bubble initialized from Reset
    val r = RegInit(empty)  // RegInit(empty) = create Reg that initialized as empty , r = sending out the curr data of reg
    // ** the important thing: Wire doesn't skip the status clock cycle
    //                         but it can store RegInit
    //
    // [CA26: Exercise 4.1] A stage register with enable and flush
    // Contract: at each clock edge the register takes `next` when `enable` is high, a bubble
    // when `flush` is high, and keeps what it holds when neither is. When both are high, it does
    // what a stall and a cancellation that meet require (work it out in handout §T4.1; `StageSpec`
    // checks it). A flush bubble is counted as a flush (its `bubble` is `flushEvent`). `bits` of
    // a bubble mean nothing (bootcamp 5.6, `Stage`).
    when(flush){
      r.valid := false.B
      r.bubble := flushEvent
    }.elsewhen(enable){
      r := next
    }
    r
  }
}
