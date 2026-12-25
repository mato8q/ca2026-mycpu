// SPDX-License-Identifier: MIT
// T4 Q3: CSR serialization

    .text
    .globl main
    .type main, @function

main:
    addi    sp, sp, -16
    sw      ra, 12(sp)

    li      t0, 8

    nop
    nop
    nop

loop:
    addi    t0, t0, -1

    .option push
    .option arch, +zicsr
    csrr    t1, mcycle   // csrr reads cycle counter value
    .option pop

    addi    t2, t1, 1   // addi need result from csrr
// CSR Serialization command to save prev inst before finish commit
// and waiting inst need to wait CSR commit
    bnez    t0, loop

    addi    t3, t1, 1
    bne     t2, t3, fail

    la      a0, message
    call    puts
    li      a0, 0
    j       finish

fail:
    li      a0, 1

finish:
    lw      ra, 12(sp)
    addi    sp, sp, 16
    ret

    .size main, . - main

    .section .rodata
message:
    .string "csr-q3: PASS"