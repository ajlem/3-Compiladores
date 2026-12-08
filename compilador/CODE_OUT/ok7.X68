    ORG    $1000
START:
* Traducción de TAC a M68K

    MOVE.B #4,D0
    TRAP   #15
    MOVE.W D1,D0
    MOVE.W D0,sumon1
    MOVE.B #4,D0
    TRAP   #15
    MOVE.W D1,D1
    MOVE.W D1,sumon2
    MOVE.W sumon1,D2
    MOVE.W sumon2,D3
    MOVE.W D2,D4
    ADD.W  D3,D4
    MOVE.W D4,sumon3
    MOVE.W sumon3,D5
    MOVE.W D5,D1
    MOVE.B #3,D0
    TRAP   #15
    MOVE.W #97,D6
    MOVE.W D6,D1
    MOVE.B #3,D0
    TRAP   #15

    SIMHALT

* Variables y Constantes
sumon1    DC.W    0    ; variable
sumon3    DC.W    0    ; variable
sumon2    DC.W    0    ; variable

    END    START
