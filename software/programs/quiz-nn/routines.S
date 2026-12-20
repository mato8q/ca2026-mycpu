// SPDX-License-Identifier: MIT
// quiz-nn: write the routines of Problem E of the quiz here, in RV32I assembly.
// The contracts are in quiz-nn.h; the checks in main.c say what each routine
// must compute, and `make -C <task> quiz` prints what it costs.
//
// Rules: base RV32I only (no M, no CSR, no ecall: scripts/quiz-check.py reads this
// object file); a0 and a1 carry the arguments and the results; s0 to s11 and sp
// must come back as they were; a routine may call another one of this file.
// quiz_states (the array of states) is defined by main.c: use
// lui/addi with %hi(quiz_states) and %lo(quiz_states). The tables of the network
// come in through the pointer in a1 of quiz_net.
// Every routine below returns zeros, so every check fails until you replace it.

    .text

    .globl quiz_rank
    .type quiz_rank, @function
quiz_rank:                      # a0 = p * 1197 + o, p = a0, o = a1
    slli    t0, a0, 3
    add     t0, t0, a0

    slli    t1, t0, 7
    slli    t2, t0, 2

    add     t1, t1, t2
    add     a0, t1, t0
    add     a0, a0, a1
    ret
    .size quiz_rank, .-quiz_rank

    .globl quiz_slot
    .type quiz_slot, @function
quiz_slot:                      # a0 = quiz_states + 130 * i, i = a0
    slli    t0, a0, 7
    slli    t1, a0, 1
    add     t0, t0, t1

    lui     t1, %hi(quiz_states)
    addi    t1, t1, %lo(quiz_states)

    add     a0, t1, t0
    ret
    .size quiz_slot, .-quiz_slot

    .globl quiz_state_copy
    .type quiz_state_copy, @function
quiz_state_copy:                # element dst = element src, dst = a0, src = a1 (even)
    # Calculate destination offset
    slli    t0, a0, 7
    slli    a0, a0, 1
    add     a0, a0, t0

    # Calculate source offset
    slli    t0, a1, 7
    slli    a1, a1, 1
    add     a1, a1, t0

    # Calculate both addresses
    lui     t0, %hi(quiz_states)
    addi    t0, t0, %lo(quiz_states)
    add     a0, a0, t0
    add     a1, a1, t0

    li      t1, 8

.Lcopy_loop:
    lw      t2, 0(a1)
    sw      t2, 0(a0)

    lw      t2, 4(a1)
    sw      t2, 4(a0)

    lw      t2, 8(a1)
    sw      t2, 8(a0)

    lw      t2, 12(a1)
    sw      t2, 12(a0)

    addi    a0, a0, 16
    addi    a1, a1, 16
    addi    t1, t1, -1
    bnez    t1, .Lcopy_loop

    # Copy the final two bytes
    lhu     t2, 0(a1)
    sh      t2, 0(a0)
    ret
    .size quiz_state_copy, .-quiz_state_copy

    .globl quiz_mul16
    .type quiz_mul16, @function
quiz_mul16:                     # a0 = a * b, a = a0, b = a1 from -4096 to 4096
    bgez    a1, .Lmul16_init
    neg     a0, a0
    neg     a1, a1

.Lmul16_init:
    li      t0, 0
    beqz    a1, .Lmul16_done

.Lmul16_loop:
    andi    t1, a1, 1
    beqz    t1, .Lmul16_skip
    add     t0, t0, a0

.Lmul16_skip:
    slli    a0, a0, 1
    srli    a1, a1, 1
    bnez    a1, .Lmul16_loop

.Lmul16_done:
    mv      a0, t0
    ret
    .size quiz_mul16, .-quiz_mul16

    .globl quiz_net
    .type quiz_net, @function
quiz_net:                       # a0 = the sine of u in Q4.12, u = a0, tables at a1
    addi    sp, sp, -32
    sw      ra, 28(sp)
    sw      s0, 0(sp)
    sw      s1, 4(sp)
    sw      s2, 8(sp)
    sw      s3, 12(sp)
    sw      s4, 16(sp)
    sw      s5, 20(sp)

    # Save input and table addresses
    mv      s0, a0
    mv      s1, a1
    addi    s2, a1, 50

    # acc = B2 * 4096
    lh      s3, 48(s1)
    slli    s3, s3, 12

    li      s4, 8

.Lnet_loop:
    # z = ((W[j] * u) >> 12) + B[j]
    lh      a0, 0(s1)
    mv      a1, s0
    call    quiz_mul16
    srai    a0, a0, 12

    lh      t0, 16(s1)
    add     a0, a0, t0

    # t = z + 16384
    li      t0, 16384
    add     a0, a0, t0

    # Clamp lower bound
    bgez    a0, .Lnet_upper
    li      a0, 0

.Lnet_upper:
    # Clamp upper bound
    li      t0, 32767
    bge     t0, a0, .Lnet_interp
    mv      a0, t0

.Lnet_interp:
    # i = t >> 10
    srli    t0, a0, 10

    # f = t & 1023
    andi    a1, a0, 1023

    # Address of TAB[i]
    slli    t0, t0, 1
    add     t0, s2, t0

    lh      s5, 0(t0)
    lh      a0, 2(t0)

    # (TAB[i+1] - TAB[i]) * f
    sub     a0, a0, s5
    call    quiz_mul16

    srai    a0, a0, 10
    add     a0, a0, s5

    # acc += V[j] * activation
    mv      a1, a0
    lh      a0, 32(s1)
    call    quiz_mul16

    add     s3, s3, a0

    # Move to the next neuron
    addi    s1, s1, 2
    addi    s4, s4, -1
    bnez    s4, .Lnet_loop

    # Return Q4.12 result
    srai    a0, s3, 12

    lw      s0, 0(sp)
    lw      s1, 4(sp)
    lw      s2, 8(sp)
    lw      s3, 12(sp)
    lw      s4, 16(sp)
    lw      s5, 20(sp)
    lw      ra, 28(sp)
    addi    sp, sp, 32
    ret
    .size quiz_net, .-quiz_net

    .globl quiz_dfs
    .type quiz_dfs, @function
quiz_dfs:                       # a0 = sum over m = n..0 of (x ^ m), n = a0, x = a1
    beqz    a0, .Ldfs_base

    # Create a stack frame
    addi    sp, sp, -16
    sw      ra, 12(sp)

    # Save x XOR n
    xor     t0, a1, a0
    sw      t0, 0(sp)

    # Recursive call: dfs(n - 1, x)
    addi    a0, a0, -1
    jal     ra, quiz_dfs

    # Add the saved value
    lw      t0, 0(sp)
    add     a0, a0, t0

    # Restore the stack frame
    lw      ra, 12(sp)
    addi    sp, sp, 16
    ret

.Ldfs_base:
    mv      a0, a1
    ret
    .size quiz_dfs, .-quiz_dfs
