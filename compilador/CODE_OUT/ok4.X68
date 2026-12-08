    ORG    $1000
START:
* Traducción de TAC a M68K

    MOVE.W #85,D0
    MOVE.W D0,nota
    MOVE.W nota,D1
    MOVE.W #90,D2
    CMP.W  D2,D1
    BGT    TRUE0
    MOVE.W #0,D3
    BRA    END1
TRUE0:
    MOVE.W #1,D3
END1:
    TST.W  D3
    BEQ    L0
    MOVE.W #65,D4
    MOVE.W D4,calificacion
    BRA    L1
L0:
    MOVE.W nota,D5
    MOVE.W #80,D6
    CMP.W  D6,D5
    BGT    TRUE2
    MOVE.W #0,D7
    BRA    END3
TRUE2:
    MOVE.W #1,D7
END3:
    TST.W  D7
    BEQ    L2
    MOVE.W #66,D0
    MOVE.W D0,calificacion
    BRA    L3
L2:
    MOVE.W #67,D1
    MOVE.W D1,calificacion
L3:
L1:
    MOVE.W calificacion,D2
    MOVE.W D2,D1
    MOVE.B #3,D0
    TRAP   #15

    SIMHALT

* Variables y Constantes
calificacion    DC.W    0    ; variable
nota    DC.W    0    ; variable

    END    START
