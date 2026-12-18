// SPDX-License-Identifier: MIT
// MyCPU is freely redistributable under the MIT License. See the file
// "LICENSE" for information on usage and redistribution of this file.

package mycpu.singlecycle

import chisel3._
import chisel3.util._
import riscv.{ASel, AluOp, BSel}

/** Execute: the ALU and the control-transfer decision.
  * execute = compute result inst & compute address load/store to decide if branch is taken or not
  * & check if the target address is misaligned or not
  *
  * The ALU is the student's own from bootcamp 5.2 and the comparator is the one from bootcamp
  * 5.4 (`riscv.BranchUnit`). The bootcamp decode table makes the ALU compute the result of an
  * arithmetic instruction, the address of a load or store, and the sum that the target of a
  * branch or jump is made from, so one adder serves all of them.
  *
  *   - `redirect`: valid when the instruction transfers control (a taken branch or a jump) to a
  *     target that is an instruction address, with that address, which may be pc + 4. A transfer
  *     to a misaligned target raises `target_misaligned` instead.
  *   - `target_misaligned`: the instruction raises the ISA's instruction-address-misaligned
  *     exception (there is no C extension). This core halts on it; from T3 on it is a trap.
  *
  * `mutant` injects a known bug for the negative checks (VER-04), one of [[Execute.mutants]]:
  *   - `sra`: an arithmetic right shift is carried out as a logical one;
  *   - `unsigned-cmp`: `slt`, `slti`, `blt` and `bge` compare as their unsigned forms do.
  *
  * It is `None` in every real build.
  * for bug, mutant = Some("sra") or Some("unsigned-cmp")
  * sra = change arithmetic right shift -> logical right shift
  * unsigned-cmp = change signed comparison -> unsigned comparison for slt, slti, blt, bge
  * None = no bug
  */
class Execute(mutant: Option[String] = None) extends Module {
  require(mutant.forall(Execute.mutants.contains), s"unknown mutant ${mutant.getOrElse("")}")
  val io = IO(new Bundle {
    val pc                = Input(UInt(32.W))         // curr inst address
    val decoded           = Input(new DecodedInst)    //result of decode inst that we just decoded
    val rs1_data          = Input(UInt(32.W))       // data from register file for rs1
    val rs2_data          = Input(UInt(32.W))       // data from register file for rs2
    val alu_result        = Output(UInt(32.W))      // alu result
    val redirect          = Output(Valid(UInt(32.W))) //if inst need to change control flow(redirect.bits), redirect.bits=dest.addr
    val target_misaligned = Output(Bool())      // is the target address of a control transfer instruction misaligned (not a multiple of 4)
  })

  // call bootcamp5.2 ALU to compute result of inst, address of load/store, and sum for branch/jump target
  val d = io.decoded

  val alu = Module(new riscv.Alu)
  alu.io.op := (mutant match {
    case Some("sra")          => Mux(d.alu_op === AluOp.Sra, AluOp.Srl, d.alu_op)
    case Some("unsigned-cmp") => Mux(d.alu_op === AluOp.Slt, AluOp.Sltu, d.alu_op)
    case _                    => d.alu_op
  }) // choose input a and b of alu
  //
  alu.io.a      := MuxLookup(d.op_a_sel, io.rs1_data)(Seq(ASel.Pc -> io.pc, ASel.Zero -> 0.U))
  alu.io.b      := Mux(d.op_b_sel === BSel.Imm, d.imm, io.rs2_data)
  io.alu_result := alu.io.out

  // the comparator decides a conditional branch from the two source registers, while the ALU is
  // busy with the sum
  val branch_unit = Module(new riscv.BranchUnit)
  // branch_funct3 is d.funct3, which `unsigned-cmp` changes (blt, bge: 100, 101 -> bltu, bgeu: bit 1 set)
  val branch_funct3 = if (mutant.contains("unsigned-cmp")) d.funct3 | Cat(d.funct3(2), 0.U(1.W)) else d.funct3
  branch_unit.io.funct3 := branch_funct3
  branch_unit.io.a      := io.rs1_data
  branch_unit.io.b      := io.rs2_data
  val transfers = Wire(Bool()) // the ISA says control goes to the target, if the target allows it
  transfers:= d.jal||d.jalr||(d.branch&&branch_unit.io.taken)    // jal & jalr always transfer control to the target, and a branch transfers control only if the comparator says so
  // [CA26: Exercise 1.4] Control transfers: the redirect, and a target that is no instruction address
  // Contract: `redirect.valid` is high in exactly the cycles in which the instruction at `pc`
  // passes control to `redirect.bits`. The Unprivileged spec gives the target of JAL, of JALR and
  // of the branches, and says which instruction raises an instruction-address-misaligned
  // exception and in which case ("Control Transfer Instructions"): `target_misaligned` is that
  // exception. An instruction that raises it passes control nowhere (bootcamp 5.4; handout §T1.3).

  //calulate target address of control transfer instruction
  val target = Mux(d.jalr,Cat(io.alu_result(31,1), 0.U(1.W)),io.alu_result) // mux(condition = j.jalr, val_if_true  = alu_result with bit 0 = 0, val_if_false = alu_result)

  //target add alignment check
  io.target_misaligned := (target(1,0)=/= 0.U(2.W)) && transfers
  io.redirect.valid := transfers && !io.target_misaligned
  io.redirect.bits := target
}
// order of execution:
// 1. transfers: wanna jal/jalr? -> 2. target: compute target address -> 3. target_misaligned: check if target is misaligned -> 4. redirect: if transfers and not misaligned, redirect to target

object Execute {

  /** The bugs `mutant` can inject (VER-04). */
  val mutants: Set[String] = Set("sra", "unsigned-cmp")
}
