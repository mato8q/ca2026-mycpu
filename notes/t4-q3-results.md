# T4 Q3: CSR Serialization Results

Supharada Jundok
Student ID: P76157014

## Experimental Configuration

- Program: csr-q3
- Counter: mcycle
- Prediction and measurement commit: f65145b
- Instruction wait states: 0
- Data wait states: 0
- Loop iterations: 8

## Measured Results

| Metric | Stall | Forward | EarlyBranch |
|---|---:|---:|---:|
| Loop instructions | 32 | 32 | 32 |
| Cycles before CSR | 16 | 16 | 16 |
| Cycles after CSR | 16 | 16 | 16 |
| Branch gap cycles | 14 | 14 | 7 |
| Predicted loop cycles | 78 | 78 | 71 |
| Measured loop cycles | 78 | 78 | 71 |
| Predicted CPI | 2.438 | 2.438 | 2.219 |
| Measured CPI | 2.438 | 2.438 | 2.219 |
| Prediction error | 0% | 0% | 0% |
| Whole-program cycles | 412 | 350 | 311 |
| Whole-program instructions | 188 | 188 | 188 |

All three variants printed `csr-q3: PASS`.

## Analysis

Each CSR instruction introduces two waiting cycles before it issues and two waiting cycles before the younger instruction can proceed.

The CSR instruction waits for older instructions in EX and MEM to complete. The younger instruction waits for the serializing CSR instruction to complete and its result to become available.

Forwarding cannot eliminate this serialization requirement.

According to the pipeline control logic, these serialization cycles belong to HPM event 8 (Other), rather than event 4 (Load-use stall). The waiting-cycle counts were derived from retirement traces, not from direct HPM counter measurements.

The total serialization cost is 32 cycles for all three variants.

Seven taken branches introduce 14 flush cycles in Stall and Forward, but only seven flush cycles in EarlyBranch.

## Conclusion

The measured loop cycle counts and CPI exactly match the predictions for all three variants.

EarlyBranch reduces branch-related overhead, while CSR serialization costs remain identical across the three variants.

## Evidence

- q3-Stall-run.log
- q3-Forward-run.log
- q3-EarlyBranch-run.log
- q3-Stall-retire.log
- q3-Forward-retire.log
- q3-EarlyBranch-retire.log
- q3-Stall.fst
- q3-Forward.fst
- q3-EarlyBranch.fst
- q3-analysis.log