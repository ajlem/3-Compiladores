    ORG    $1000
FUNC_sumar:
    LINK    A6,#0
    MOVE.W  8(A6),D0 ; param b
    MOVE.W  10(A6),D1 ; param a
    MOVE.W D1,D0
    MOVE.W D3,D2
    MOVE.W D0,D4
    ADD.W  D2,D4
    MOVE.W D4,D5
    MOVE.W D5,D6
    MOVE.W D6,D0
    UNLK    A6
    RTS
FUNC_laNadaAbsoluta:
    LINK    A6,#0
    MOVE.W  8(A6),D0 ; param b
    MOVE.W  10(A6),D1 ; param a
    MOVE.W #122,D7
    MOVE.W D7,D0
    UNLK    A6
    RTS
START:
* Traducción de TAC a M68K

    MOVE.W #22,D1
    MOVE.W D1,x
    MOVE.W #33,D2
    MOVE.W D2,y
    MOVE.W x,D3
    MOVE.W y,D4
    MOVE.W D3,-(SP)
    MOVE.W D4,-(SP)
    JSR    FUNC_sumar
    ADDQ.L #4,SP
    MOVE.W D0,D5
    MOVE.W D5,suma
    MOVE.W suma,D6
    MOVE.W D6,D1
    MOVE.B #3,D0
    TRAP   #15

    SIMHALT

* Variables y Constantes
suma    DC.W    0    ; variable
x    DC.W    0    ; variable
y    DC.W    0    ; variable

    END    START
