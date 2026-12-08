    ORG    $1000
FUNC_myFunc:
    LINK    A6,#0
    MOVE.W  8(A6),D0 ; param b
    MOVE.W  10(A6),D1 ; param a
    MOVE.W D1,D0
    MOVE.W D3,D2
    MOVE.W D0,D4
    ADD.W  D2,D4
    MOVE.W D4,D5
    MOVE.W #1111,D6
    MOVE.W D6,D1
    MOVE.B #3,D0
    TRAP   #15
    MOVE.W D5,D7
    MOVE.W D7,D1
    MOVE.B #3,D0
    TRAP   #15
    MOVE.W #1111,D0
    MOVE.W D0,D1
    MOVE.B #3,D0
    TRAP   #15
    MOVE.W D5,D1
    MOVE.W D1,D0
    UNLK    A6
    RTS
START:
* Traducción de TAC a M68K

    MOVE.B #4,D0
    TRAP   #15
    MOVE.W D1,D2
    MOVE.W D2,i1
    MOVE.B #4,D0
    TRAP   #15
    MOVE.W D1,D3
    MOVE.W D3,i2
    MOVE.W i1,D4
    MOVE.W i2,D5
    MOVE.W D4,-(SP)
    MOVE.W D5,-(SP)
    JSR    FUNC_myFunc
    ADDQ.L #4,SP
    MOVE.W D0,D6
    MOVE.W D6,res
    MOVE.W res,D7
    MOVE.W D7,D1
    MOVE.B #3,D0
    TRAP   #15

    SIMHALT

* Variables y Constantes
res    DC.W    0    ; variable
i1    DC.W    0    ; variable
i2    DC.W    0    ; variable

    END    START
