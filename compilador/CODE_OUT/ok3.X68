    ORG    $1000
START:
* Traducción de TAC a M68K

* Array arr asignado
    MOVE.W #0,D0
    MOVE.W D0,i
    MOVE.W #0,D1
    MOVE.W D1,i
L0:
    MOVE.W i,D2
    MOVE.W #5,D3
    CMP.W  D3,D2
    BLT    TRUE0
    MOVE.W #0,D4
    BRA    END1
TRUE0:
    MOVE.W #1,D4
END1:
    TST.W  D4
    BEQ    L1
    MOVE.W i,D5
    MOVE.W #2,D6
    MOVE.W D5,D7
    MULS.W D6,D7
    MOVE.W i,D0
    LEA    arr,A2
    LSL.W  #1,D0
    ADD.W  D0,A2
    MOVE.W A2,D2
    MOVE.W i,D3
    MOVE.W #1,D4
    MOVE.W D3,D5
    ADD.W  D4,D5
    MOVE.W D5,i
    BRA    L0
L1:
    MOVE.W #0,D6
    MOVE.W D6,i
L2:
    MOVE.W i,D7
    MOVE.W #5,D0
    CMP.W  D0,D7
    BLT    TRUE2
    MOVE.W #0,D1
    BRA    END3
TRUE2:
    MOVE.W #1,D1
END3:
    TST.W  D1
    BEQ    L3
    MOVE.W i,D2
    LEA    arr,A5
    LSL.W  #1,D2
    ADD.W  D2,A5
    MOVE.W (A5),D4
    MOVE.W D4,D1
    MOVE.B #3,D0
    TRAP   #15
    MOVE.W i,D5
    MOVE.W #1,D6
    MOVE.W D5,D7
    ADD.W  D6,D7
    MOVE.W D7,i
    BRA    L2
L3:
    MOVE.W D1,D0
    MOVE.W D0,loopInfinito
L4:
    MOVE.W loopInfinito,D2
    MOVE.W D1,D3
    CMP.W  D3,D2
    BEQ    TRUE4
    MOVE.W #0,D4
    BRA    END5
TRUE4:
    MOVE.W #1,D4
END5:
    TST.W  D4
    BEQ    L5
    MOVE.W #1,D5
    MOVE.W D5,hola
    BRA    L4
L5:
L6:
    MOVE.W D1,D6
    MOVE.W D1,D7
    CMP.W  D7,D6
    BEQ    TRUE6
    MOVE.W #0,D0
    BRA    END7
TRUE6:
    MOVE.W #1,D0
END7:
    TST.W  D0
    BEQ    L7
    MOVE.W #2,D1
    MOVE.W D1,hola
    BRA    L6
L7:
L8:
    MOVE.W i,D2
    MOVE.W #1,D3
    MOVE.W #3,D4
    MOVE.W #4,D5
    MOVE.W D4,D6
    MULS.W D5,D6
    MOVE.W D3,D7
    ADD.W  D6,D7
    MOVE.W #5,D0
    MOVE.W #5,D1
    MOVE.W D0,D2
    EXT.L  D2
    DIVS.W D1,D2
    MOVE.W D7,D3
    SUB.W  D2,D3
    CMP.W  D3,D2
    BLT    TRUE8
    MOVE.W #0,D4
    BRA    END9
TRUE8:
    MOVE.W #1,D4
END9:
    TST.W  D4
    BEQ    L9
    MOVE.W #33,D5
    MOVE.W D5,hola
    BRA    L8
L9:

    SIMHALT

* Variables y Constantes
loopInfinito    DC.W    0    ; variable
i    DC.W    0    ; variable
hola    DC.W    0    ; variable
arr    DS.W    100  ; array (100 palabras)

    END    START
