# T3 Q1: Measurement and Analysis
Supharada Jundok
Student ID: P76157014

## Measurement Results

| Metric | Predicted | Measured |
|---|---:|---:|
| Checksum | 87894732 | 87894732 |
| Interrupts during checksum | 6 | 6 |
| Additional interrupts | 2 | 2 |
| Total interrupts | 8 | 8 |
| Exit code | 0 | 0 |

- Total cycles: 144076
- Retired instructions: 40550
- CPI: 3.553
- Prediction commit: fab6089
- Simulation nonce: a2fde0252129

## Timer Interrupts

Cycle numbers are reconstructed from retire records and idle lines, starting at cycle zero.

| Interrupt | Timer deadline | Trap cycle | Interrupted PC | Instruction |
|---|---:|---:|---|---|
| 1 | 312 | 312 | 0x80000230 | lw |
| 2 | 608 | 608 | 0x80000254 | xor |
| 3 | 904 | 904 | 0x80000248 | divu |
| 4 | 1200 | 1200 | 0x8000023c | add |
| 5 | 1496 | 1496 | 0x80000230 | lw |
| 6 | 1792 | 1792 | 0x80000254 | xor |
| 7 | 140269 | 140271 | 0x800002ec | csrc |
| 8 | 140564 | 140566 | 0x800002ec | csrc |

The first three interrupts entered the trap vector at 0x80000044 with cause 0x80000007, mtval zero, and mip equal to 0x80.

## Interrupt During Division

The third interrupt occurred during the unsigned division at PC 0x80000248.

- Cycles 870–903: incomplete division.
- Cycle 904: timer interrupt.
- Cycle 972: mret returns to 0x80000248.
- Cycles 973–1006: restarted divider stalls.
- Cycle 1007: division retires and writes 0x02bb55de to a4.

The interrupted division lost 34 cycles. The restarted division required 35 cycles, including its retirement cycle.

The incomplete division did not modify its destination register. This preserves precise architectural state.

## Waiting for Interrupts

The two WFI instructions waited for 242 and 222 idle cycles, respectively.

Both instructions woke when the timer interrupt became pending. The interrupt was taken after the following instruction enabled global interrupts.

## Cycle Accounting

| Event | Extra cycles |
|---|---:|
| 3030 completed division or remainder instructions | 103020 |
| Interrupted division | 34 |
| First WFI | 242 |
| Second WFI | 222 |
| Eight trap records | 8 |
| Total | 103526 |

144076 - 40550 = 103526

103020 + 34 + 242 + 222 + 8 = 103526

The complete cycle difference is accounted for, with zero unexplained cycles.

## Comparison
