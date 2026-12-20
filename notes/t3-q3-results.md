# T3 Q3: Performance Counter Measurement
Supharada Jundok
Student ID: P76157014

Prediction commit: f698600

## Measured Results

| Counter | Original | Delayed freeze |
|---|---:|---:|
| mcycle | 5003 | 5004 |
| minstret | 651 | 652 |
| Event 1 | 4352 | 4352 |
| Event 2 | 129 | 129 |
| Event 3 | 0 | 0 |
| Event 4 | 0 | 0 |
| Event 5 | 0 | 0 |
| Event 6 | 0 | 0 |
| Event 7 | 0 | 0 |
| Event 8 | 0 | 0 |

Both measurements match the predictions exactly.

The work result remains 106b6b0d.

## Partition Identity

Original:

5003 - 651 = 4352

Delayed freeze:

5004 - 652 = 4352

Both configurations satisfy the partition identity.

## Effect of Delaying the Freeze

One nop instruction was inserted immediately before the final counter freeze.

The additional instruction consumes one clock cycle and retires normally. Therefore, mcycle and minstret each increase by one.

It does not perform division, take a branch, raise a trap, or introduce a stall. Consequently, all eight performance event counters remain unchanged.

The entire program also increases from 18132 to 18133 cycles and from 11808 to 11809 retired instructions.
