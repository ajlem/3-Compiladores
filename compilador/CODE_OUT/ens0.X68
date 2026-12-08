    ORG    $1000
START:
* Traducción de TAC a M68K

    MOVE.B #4,D0
    TRAP   #15
    MOVE.W D1,D0
    MOVE.W D0,result
    MOVE.W result,D1
    MOVE.W D1,D1
    MOVE.B #3,D0
    TRAP   #15
    MOVE.B #4,D0
    TRAP   #15
    MOVE.W D1,D2
    MOVE.W D2,sumon1
    MOVE.B #4,D0
    TRAP   #15
    MOVE.W D1,D3
    MOVE.W D3,sumon2
    MOVE.W sumon1,D4
    MOVE.W sumon2,D5
    MOVE.W D4,D6
    ADD.W  D5,D6
    MOVE.W D6,sumon3
    MOVE.W sumon3,D7
    MOVE.W D7,D1
    MOVE.B #3,D0
    TRAP   #15
    MOVE.W sumon1,D0
    MOVE.W sumon2,D1
    MOVE.W D0,D2
    SUB.W  D1,D2
    MOVE.W D2,sumon4
    MOVE.W sumon4,D3
    MOVE.W D3,D1
    MOVE.B #3,D0
    TRAP   #15
    MOVE.W sumon1,D4
    MOVE.W sumon2,D5
    MOVE.W D4,D6
    EXT.L  D6
    DIVS.W D5,D6
    MOVE.W D6,sumon5
    MOVE.W sumon5,D7
    MOVE.W D7,D1
    MOVE.B #3,D0
    TRAP   #15
    MOVE.W sumon1,D0
    MOVE.W sumon2,D1
    MOVE.W D0,D2
    MULS.W D1,D2
    MOVE.W D2,sumon6
    MOVE.W sumon6,D3
    MOVE.W D3,D1
    MOVE.B #3,D0
    TRAP   #15
    MOVE.W sumon6,D4
    MOVE.W sumon3,D5
    CMP.W  D5,D4
    BGT    TRUE0
    MOVE.W #0,D6
    BRA    END1
TRUE0:
    MOVE.W #1,D6
END1:
    MOVE.W sumon1,D7
    MOVE.W #10,D0
    CMP.W  D0,D7
    BEQ    TRUE2
    MOVE.W #0,D1
    BRA    END3
TRUE2:
    MOVE.W #1,D1
END3:
    MOVE.W D6,D2
    TST.W  D6
    BEQ    AND_FALSE4
    TST.W  D1
    BEQ    AND_FALSE4
    MOVE.W #1,D2
    BRA    AND_END5
AND_FALSE4:
    MOVE.W #0,D2
AND_END5:
    TST.W  D2
    BEQ    L0
    MOVE.W #777,D3
    MOVE.W D3,D1
    MOVE.B #3,D0
    TRAP   #15
L0:
    MOVE.W #10,D4
    MOVE.W D4,i
L2:
    MOVE.W i,D5
    MOVE.W #0,D6
    CMP.W  D6,D5
    BGT    TRUE6
    MOVE.W #0,D7
    BRA    END7
TRUE6:
    MOVE.W #1,D7
END7:
    TST.W  D7
    BEQ    L3
    MOVE.W i,D0
    MOVE.W D0,D1
    MOVE.B #3,D0
    TRAP   #15
    MOVE.W i,D1
    MOVE.W #1,D2
    MOVE.W D1,D3
    SUB.W  D2,D3
    MOVE.W D3,i
    BRA    L2
L3:

    SIMHALT

* Variables y Constantes
result    DC.W    0    ; variable
sumon1    DC.W    0    ; variable
sumon3    DC.W    0    ; variable
sumon2    DC.W    0    ; variable
i    DC.W    0    ; variable
sumon5    DC.W    0    ; variable
sumon4    DC.W    0    ; variable
sumon6    DC.W    0    ; variable

    END    START
