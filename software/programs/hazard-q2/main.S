// SPDX-License-Identifier: MIT
// T4 Q2: ALU-to-load address hazard

    .text
    .globl main
    .type main, @function

main:
    addi    sp, sp, -16
    sw      ra, 12(sp)
    sw      s0, 8(sp)

    la      t1, cell
    srli    t1, t1, 1
    li      t0, 8
    li      t2, 42

    nop
    nop
    nop

loop:
    addi    t0, t0, -1
    add     a1, t1, t1
    lw      s0, 0(a1)
    bnez    t0, loop

    nop
    nop
    nop

    bne     s0, t2, fail

    la      a0, message
    call    puts
    li      a0, 0
    j       finish

fail:
    li      a0, 1

finish:
    lw      s0, 8(sp)
    lw      ra, 12(sp)
    addi    sp, sp, 16
    ret

    .size main, . - main

    .data
    .balign 4
cell:
    .word 42

    .section .rodata
message:
    .string "hazard-q2: PASS"