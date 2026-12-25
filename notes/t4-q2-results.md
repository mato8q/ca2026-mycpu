# T4 Q2: Hazard Measurement Results

Supharada Jundok
Student ID: P76157014

## Prediction and Measurement

| Variant | Predicted stalls | Actual stalls | Predicted flushes | Actual flushes |
|---|---:|---:|---:|---:|
| Stall | 16 | 16 | 14 | 14 |
| Forward | 0 | 0 | 14 | 14 |
| EarlyBranch | 0 | 0 | 7 | 7 |

All predictions match the measurements exactly.

## Program Performance

| Variant | Cycles | Instret | CPI |
|---|---:|---:|---:|
| Stall | 460 | 220 | 2.091 |
| Forward | 371 | 220 | 1.686 |
| EarlyBranch | 325 | 220 | 1.477 |

All three variants produce the expected output and exit successfully.

## Retirement Trace and Waveform

The ADD instruction is located at PC 0x80000074, and the dependent LW instruction is located at PC 0x80000078.

In the Stall variant, the first ADD and LW retire at cycles 65 and 68, respectively. The two intervening idle cycles confirm the predicted data hazard.

The Surfer waveform also shows the hazard stall signal asserted for two clock cycles, approximately between 3857 and 3861 ps.

Forwarding removes this dependency stall in both Forward and EarlyBranch. EarlyBranch additionally reduces the flush penalty of each taken loop branch from two cycles to one.

The waveform files and retirement logs are retained as experimental evidence.