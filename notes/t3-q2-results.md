# T3 Q2: Timer Tick Divisor Results
Supharada Jundok
Student ID: P76157014

Prediction commit: 4f291d2599

## Prediction Comparison

- Assigned tick divisor: 22
- Predicted cycles: 268129
- Measured cycles: 268129
- Prediction error: 0%

## irqtrap Results

| Metric | Divisor 1 | Divisor 22 |
|---|---:|---:|
| Checksum | 88080046 | 88080046 |
| Interrupts during checksum | 6 | 0 |
| Total interrupts | 8 | 8 |
| Cycles | 35528 | 268129 |
| Retired instructions | 31550 | 201186 |

The timer period increases from 1500 to 33000 processor cycles. The checksum finishes before the first interrupt, so the initial interrupts occur during polling instead of checksum computation.

The checksum, total interrupt count, and final interrupt register values remain unchanged.

## WFI Analysis

| WFI | Default wait cycles | Assigned wait cycles |
|---|---:|---:|
| First | 1485 | 32966 |
| Second | 1465 | 32949 |
| Total | 2950 | 65915 |

The first and second WFI instructions retire at cycles 231594 and 264616.

Additional waiting cycles:

65915 - 2950 = 62965

Additional retired instructions:

201186 - 31550 = 169636

Total additional cycles:

62965 + 169636 = 232601

268129 - 35528 = 232601

The entire cycle increase is accounted for. The difference between the two WFI waiting times is caused by timer phase and handler execution.

## perf Results

Both configurations produced identical counter values.

- mcycle: 3552
- minstret: 1410
- Event 1: 2142
- Event 2: 128
- Events 3–8: 0
- Total cycles: 17028
- Total retired instructions: 12846

The measured workload does not depend on timer ticks.

## Co-simulation

All 16 programs passed with TICK_DIVISOR=22.

The golden model uses the same timer configuration, allowing the interrupt timing and architectural state to remain consistent with the hardware implementation.
