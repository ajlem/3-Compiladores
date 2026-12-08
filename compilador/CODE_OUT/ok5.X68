    ORG    $1000
FUNC_cuadrado:
    LINK    A6,#0
    MOVE.W  8(A6),D0 ; param x
    MOVE.W D1,D0
    MOVE.W D1,D2
    MOVE.W D0,D3
    MULS.W D2,D3
    MOVE.W D3,D0
    UNLK    A6
    RTS
START:
* Traducción de TAC a M68K

    MOVE.B #4,D0
    TRAP   #15
    MOVE.W D1,D4
    MOVE.W D4,n
    MOVE.W n,D5
    MOVE.W D5,-(SP)
    JSR    FUNC_cuadrado
    ADDQ.L #2,SP
    MOVE.W D0,D6
    MOVE.W D6,resultado
    MOVE.W resultado,D7
    MOVE.W D7,D1
    MOVE.B #3,D0
    TRAP   #15

    SIMHALT

* Variables y Constantes
resultado    DC.W    0    ; variable
n    DC.W    0    ; variable

    END    START
