    ORG    $1000
START:
* Traducción de TAC a M68K

    MOVE.W #5,D0
    MOVE.W D0,a
    MOVE.W D2,D1
    MOVE.W D1,b
    MOVE.W D4,D3
    MOVE.W D3,c
    MOVE.W #120,D5
    MOVE.W D5,d
    MOVE.W #10,D6
    MOVE.W D6,LIMITE
    MOVE.W #90,D7
    MOVE.W D7,CH
    MOVE.W a,D0
    MOVE.W D0,D1
    MOVE.B #3,D0
    TRAP   #15
    MOVE.W b,D1
    MOVE.W D1,D1
    MOVE.B #3,D0
    TRAP   #15
    MOVE.W c,D2
    MOVE.W D2,D1
    MOVE.B #3,D0
    TRAP   #15
    MOVE.W d,D3
    MOVE.W D3,D1
    MOVE.B #3,D0
    TRAP   #15
    MOVE.W LIMITE,D4
    MOVE.W D4,D1
    MOVE.B #3,D0
    TRAP   #15
    MOVE.W CH,D5
    MOVE.W D5,D1
    MOVE.B #3,D0
    TRAP   #15

    SIMHALT

* Variables y Constantes
a    DC.W    0    ; variable
b    DC.W    0    ; variable
c    DC.W    0    ; variable
LIMITE    DC.W    0    ; variable
d    DC.W    0    ; variable
CH    DC.W    0    ; variable

    END    START
