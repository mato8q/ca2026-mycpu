# T5 Q3: RAM and VGA palette stores
Supharada Jundok
std id: P76157014

## Configuration

- Assigned device: VGA palette entry, address 0x20000040.
- RAM address: 0x80001ce0 in this linked program.
- Forward, rv32im_zicsr, RAM_WAIT=0, SYNC_READ=1.
- Program: software/programs/device-q3/main.S; commit 9c8095b.
- Prediction: notes/t5-q3.md, commit 123ef32, pushed before the simulation.
- Each loop executes eight stores of 0x00123456, with identical instruction sequences (sw, addi, bnez). The program checks readback from both locations.

## Prediction versus ground truth

| Measurement | RAM | VGA |
|---|---:|---:|
| Predicted cycles/store (from the prediction discussion) | 6 | 7 |
| First store retirement cycle | 69 | 130 |
| Last store retirement cycle | 118 | 186 |
| Number of intervals | 7 | 7 |
| Measured interval cycles | 49 | 56 |
| Measured cycles/store | 7 | 8 |
| Error (measured minus predicted) | +1 | +1 |
| AW/W to B response latency (waveform) | 1 | 2 |

The committed prediction is the authoritative original. The observed interval is (last store retirement cycle - first store retirement cycle) / (8 - 1). It includes the loop's addi and branch as well as the store, and is not the isolated AXI transaction latency. Both predicted values are one cycle lower than measured, but the predicted one-cycle difference is correct. The identical loop overhead and the extra registered device response stage explain the relative difference. The precise cause of the shared one-cycle prediction error has not been isolated.

The complete simulation printed device-q3: PASS, cycles=574, instret=241. The retire log lists RAM stores at 69,76,83,90,97,104,111,118 and VGA stores at 130,138,146,154,162,170,178,186. All eight stores in each loop have the expected address and data.

## AXI timing and crossbar

AW and W transfer independently when VALID and READY are high. In this run both transfer together. The device address selects the VGA region rather than RAM in the crossbar; the write selection is held until its response is returned to the correct master. At RAM_WAIT=0, the RAM responds one clock after the two transfers. The MemPortSlave has one-entry AW and W queues: the device sees the request in the following cycle, and the registered B response is available in the cycle after that. VGA accepts the MemPort request and responds immediately at its own interface, so AXI sees BVALID two cycles after AW/W.

The focused VGA waveform shows two full device transactions, with each AW/W pulse separated from its BVALID pulse by 4 ps (two displayed clock periods of 2 ps). The RAM waveform shows two full RAM transactions separated from BVALID by 2 ps (one displayed clock period). These are simulation time units, not a claim about the physical CPU clock frequency.

| VGA transaction cycle | AWVALID | AWREADY | WVALID | WREADY | BVALID | BREADY (RTL) |
|---|---:|---:|---:|---:|---:|---:|
| N: AW/W transfer | 1 | 1 | 1 | 1 | 0 | 1 |
| N+1: device request | 0 | 0 | 0 | 0 | 0 | 1 |
| N+2: B transfer | 0 | 0 | 0 | 0 | 1 | 1 |

BREADY is tied high in the master RTL; it is not present in the captured signals. The request at N+1 is the internal MemPort behavior described by the RTL, not an independently captured internal signal. The device operation is not repeated while the response is outstanding. The VGA loop's AW/W pulses repeat every eight clock periods; the RAM loop's pulses repeat every seven, consistent with the retire log.

The complete run is the evidence of program success. Focused FST runs were intentionally limited to capture selected cycles; a timeout from such a run is not a complete program failure. Raw traces and logs are stored on the Mac.
