package metropolia.myapplication.data.local.seeders

import metropolia.myapplication.data.local.AlgorithmVariantEntity

// Additional solutions from oll.json and PLL JSON.json, grouped by their existing case IDs.
internal val additionalStarterVariants = buildList {
    fun variants(id: String, vararg moves: String) {
        for (sequence in moves) add(AlgorithmVariantEntity(id, sequence))
    }

    variants("1",
        "y R U' R2 D' r U' r' D R2 U R'",
        "f R U R' U' R f' U' r' U' R U M'",
        "L' U2 L2 F' L' F U2 L F' L' F",
    )

    variants("2",
        "y' R U' R2 D' r U r' D R2 U R'",
        "F R U R' U' S R U R' U' f'",
        "y r U r' U2 R U2 R' U2 r U' r'",
        "F R U R' U' F' f R U R' U' f'",
    )

    variants("3",
        "y' f R U R' U' f' U' F R U R' U' F'",
        "y R' F2 R2 U2 R' F R U2 R2 F2 R",
        "M R U R' U r U2 r' U M'",
    )

    variants("4",
        "y' R' F2 R2 U2 R' F' R U2 R2 F2 R",
        "y' f R U R' U' f' U F R U R' U' F'",
        "R' F R F' U' S R' U' R U R S'",
        "y F U R U' R' F' U' F R U R' U' F'",
    )

    variants("5",
        "r' U2 R U R' U r",
        "y2 R' F2 r U r' F R",
        "y2 R' F2 L F L' F R",
    )

    variants("6",
        "F U' R2 D R' U' R D' R2 U F'",
        "y2 l U2 L' U' L U' l'",
        "L F2 l' U' l F' L'",
    )

    variants("7",
        "S' R U R' U R U2 R' U S",
        "L' U2 L U2 L F' L' F",
        "y2 f R U R' U' f' y2 F R' F' r U R U' r'",
    )

    variants("8",
        "y2 r' U' R U' R' U2 r",
        "R U2 R' U2 R' F R F'",
        "R' F' r U' r' F2 R",
    )

    variants("9",
        "R U2 R' U' S' R U' R' S",
        "y' L' U' L U' L F' L' F L' U2 L",
        "y2 F' U' F r U' r' U r U r'",
    )

    variants("10",
        "y F U F' R' F R U' R' F' R",
        "y M' R' U2 R U R' U R U M",
        "y2 L' U' L U L F' L2 U' L U F",
    )

    variants("11",
        "r' R2 U R' U R U2 R' U M'",
        "M R U R' U R U2 R' U M'",
        "S R U R' U R U2 R' U2 S'",
    )

    variants("12",
        "y' M' R' U' R U' R' U2 R U' M",
        "F R U R' U' F' U F R U R' U' F'",
        "y' S R' U' R U' R' U2 R U2 S'",
        "y M L' U' L U' L' U2 L U' M'",
    )

    variants("13",
        "F U R U2 R' U' R U R' F'",
        "r U' r' U' r U r' F' U F",
        "y2 f R U R2 U' R' U R U' f'",
    )

    variants("14",
        "r U R' U' r' F R2 U R' U' F'",
        "l' U l U l' U' l F U' F'",
        "S R U R' U' R' F R2 U R' U' f'",
    )

    variants("15",
        "r' U' r R' U' R U r' U r",
        "r' U' M' U' R U r' U r",
        "y2 R' F' R L' U' L U R' F R",
    )

    variants("16",
        "r U M U R' U' r U' r'",
        "y2 R' F R U R' U' F' R U' R' U2 R",
        "y2 l U l' L U L' U' l U' l'",
    )

    variants("17",
        "R U R' U R' F R F' U2 R' F R F'",
        "y2 F R' F' R U S' R U' R' S",
        "y' F' r U r' U' S r' F r S'",
    )

    variants("18",
        "y R U2 R2 F R F' U2 M' U R U' r'",
        "y F S' R U' R' S R U2 R' U' F'",
        "R D r' U' r D' R' U' R2 F R F' R",
    )

    variants("19",
        "y S' R U R' S U' R' F R F'",
        "M U R U R' U' M' R' F R F'",
        "R' U2 F R U R' U' F2 U2 F R",
        "r' R U R U R' U' r R2 F R F'",
    )

    variants("20",
        "M' U2 M U2 M' U M U2 M' U2 M",
        "S' R U R' S U' M' U R U' r'",
        "S R' U' R U R U R U' R' S'",
    )

    variants("21",
        "R U R' U R U' R' U R U2 R'",
        "y F R U R' U' R U R' U' R U R' U' F'",
        "R' U' R U' R' U R U' R' U2 R",
    )

    variants("22",
        "f R U R' U' S' R U R' U' F'",
        "R' U2 R2 U R2 U R2 U2 R'",
        "f R U R' U' f' F R U R' U' F'",
    )

    variants("23",
        "R2 D R' U2 R D' R' U2 R'",
        "R U R' U R U2 R2 U' R U' R' U2 R",
        "y R U R' U' R U' R' U2 R U' R' U2 R U R'",
    )

    variants("24",
        "y2 R' F' r U R U' r' F",
        "y R U R D R' U' R D' R2",
        "y' x' R U R' D R U' R' D' x",
    )

    variants("25",
        "R U2 R D R' U2 R D' R2",
        "F R' F' r U R U' r'",
        "x R' U R D' R' U' R D x'",
    )

    variants("26",
        "R' U' R U' R' U2 R",
        "y2 L' U' L U' L' U2 L",
        "y2 L' U R U' L U R'",
    )

    variants("27",
        "y' R' U2 R U R' U R",
        "y L' U2 L U L' U L",
        "y2 L U L' U L U2 L'",
    )

    variants("28",
        "r U R' U' M U R U' R'",
        "R' F R S R' F' R S'",
        "y2 M' U M U2 M' U M",
    )

    variants("29",
        "r2 D' r U r' D r2 U' r' U' r",
        "y S' R U R' U' R' F R F' U S",
        "M U R U R' U' R' F R F' M'",
    )

    variants("30",
        "y2 F U R U2 R' U' R U2 R' U' F'",
        "y' r' D' r U' r' D r2 U' r' U r U r'",
        "y S' R' U' R f R' U R U' F'",
    )

    variants("31",
        "y S R U R' U' f' U' F",
        "y2 S' L' U' L U L F' L' f",
        "y' F R' F' R U R U R' U' R U' R'",
    )

    variants("32",
        "S R U R' U' R' F R f'",
        "R U B' U' R' U R B R'",
        "y' R' F R F' U' r U' r' U r U r'",
    )

    variants("33",
        "y2 L' U' L U L F' L' F",
        "y2 r' F' r U r U' r' F",
        "R U R' F' U' F R U' R'",
    )

    variants("34",
        "y f R f' U' r' U' R U M'",
        "F R U R' U' R' F' r U R U' r'",
        "y2 R U R' U' B' R' F R F' B",
    )

    variants("35",
        "f R U R' U' f' R U R' U R U2 R'",
        "R U2 R' d' R' F R U' R' F' R",
        "y L' U2 L2 F' L' F L' U2 L",
    )

    variants("36",
        "y R U R2 F' U' F U R2 U2 R'",
        "y2 R U R' F' R U R' U' R' F R U' R' F R F'",
        "R U R' U' F' U2 F U R U R'",
    )

    variants("37",
        "F R U' R' U' R U R' F'",
        "y F' r U r' U' r' F r",
        "R F R2 F' R U R2 U' R2",
    )

    variants("38",
        "y F R U' R' S U' R U R' f'",
        "r U R' U' r' F R U R U' R' F'",
        "y2 L U L' U L U' L' U' L' B L B'",
    )

    variants("39",
        "y' f' r U r' U' r' F r S",
        "y' R U R' F' U' F U R U2 R'",
        "y' f' L F L' U' L' U L S",
    )

    variants("40",
        "y' f R' F' R U R U' R' S'",
        "R r D r' U r D' r' U' R'",
        "y' L' U' L F U F' U' L' U2 L",
    )

    variants("41",
        "y2 F U R2 D R' U' R D' R2 F'",
        "y' S U' R' F' U' F U R S'",
        "M U' F' L' U' L U F M'",
    )

    variants("42",
        "y F S' R U R' U' F' U S",
        "y R' F R F' R' F R F' R U R' U' R U R'",
        "y R' U' F2 u' R U R' D R2 B",
    )

    variants("43",
        "y R' U' F' U F R",
        "f' L' U' L U f",
        "B' U' R' U R B",
    )

    variants("44",
        "f R U R' U' f'",
        "y R U B U' B' R'",
        "y' L U F U' F' L'",
    )

    variants("45",
        "y R' F' U' F U R",
        "y2 f U R U' R' f'",
        "y2 F' L' U' L U F",
    )

    variants("46",
        "R' F' U' F R U' R' U2 R",
        "y F R U R' U' F' U' R U R' U R U2 R'",
        "l' U2 L2 F' L' F U L' U l",
    )

    variants("47",
        "y' F R' F' R U2 R U' R' U R U2 R'",
        "F' L' U' L U L' U' L U F",
        "y' R' F' U' F U F' U' F U R",
    )

    variants("48",
        "y2 f U R U' R' U R U' R' f'",
        "F l F l' U' l F l' U' F'",
        "R U2 R' U' R U R' U2 R' F R F'",
    )

    variants("49",
        "l U' l2 U l2 U l2 U' l",
        "R B' R2 F R2 B R2 F' R",
        "y2 R' F R' F' R2 U2 B' R B R'",
    )

    variants("50",
        "y2 R' F R2 B' R2 F' R2 B R'",
        "y' R U2 R' U' R U' R' F R U R' U' F'",
        "y2 l' U l2 U' l2 U' l2 U l'",
    )

    variants("51",
        "f R U R' U' R U R' U' f'",
        "y' R' U' R' F R F' R U' R' U2 R",
        "y r' F' U' F U F' U' F U r",
    )

    variants("52",
        "y2 R' F' U' F U' R U R' U R",
        "R U R' U R d' R U' R' F'",
        "R U R' U R U' y R U' R' F'",
    )

    variants("53",
        "r' U' R U' R' U R U' R' U2 r",
        "y2 l' U' L U' L' U L U' L' U2 l",
        "y r' U2 R U R' U' R U R' U r",
    )

    variants("54",
        "r U R' U R U' R' U R U2 r'",
        "y' r U r' R U R' U' R U R' U' r U' r'",
        "y2 l U L' U L U' L' U L U2 l'",
    )

    variants("55",
        "y R' F U R U' R2 F' R2 U R' U' R",
        "R U2 R2 U' R U' R' U2 F R F'",
        "r U2 R2 F R F' U2 r' F R F'",
    )

    variants("56",
        "r U r' U R U' R' U R U' R' r U' r'",
        "r U r' U R U' R' M' U R U2 r'",
        "F R U R' U' R F' r U R' U' r'",
    )

    variants("57",
        "y R U' R' S' R U R' S",
        "y R U R' S' R U' R' S",
        "R U R' U' R' r U R U' r'",
    )

    variants("Aa-perm",
        "x R' U R' D2 R U' R' D2 R2 x'",
        "y' x L2 D2 L' U' L D2 L' U L'",
        "l' U R' D2 R U' R' D2 R2 x'",
        "y x' R2 D2 R' U' R D2 R' U R' x",
    )

    variants("Ab-perm",
        "x R2 D2 R U R' D2 R U' R x'",
        "y' x L U' L D2 L' U L D2 L2",
        "y x' R U' R D2 R' U R D2 R2 x",
        "R' B' R U' R D R' U R D' R2 B R",
    )

    variants("E-perm",
        "y x' R U' R' D R U R' D' R U R' D R U' R' D' x",
        "y R' U' R' D' R U' R' D R U R' D' R U R' D R2",
        "R2 U F' R' U R U' R' U R U' R' U R U' F U' R2",
        "y x' L' U L D' L' U' L D L' U' L D' L' U L D",
    )

    variants("F-perm",
        "y R' F R f' R' F R2 U R' U' R' F' R2 U R' S",
        "R' U R U' R2 F' U' F U R F R' F' R2",
        "y R2 F R F' R' U' F' U F R2 U R' U' R",
    )

    variants("Ga-perm",
        "R2 U R' U R' U' R U' R2 D U' R' U R D'",
        "R2 u R' U R' U' R u' R2 F' U F",
        "y R U R' F' R U R' U' R' F R U' R' F R2 U' R' U' R U R' F'",
        "L2 F2 L' U2 L' U2 L F' L' U' L U L F' L2",
    )

    variants("Gb-perm",
        "D R' U' R U D' R2 U R' U R U' R U' R2",
        "y F' U' F R2 u R' U R U' R u' R2",
        "R' d' F R2 u R' U R U' R u' R2",
    )

    variants("Gc-perm",
        "R2 U' R U' R U R' U R2 D' U R U' R' D",
        "y2 R2 F2 R U2 R U2 R' F R U R' U' R' F R2",
        "D R2 U' R U' R U R' U R2 D' U R U' R'",
        "R2 u' R U' R U R' u R2 f R' f'",
    )

    variants("Gd-perm",
        "D' R U R' U' D R2 U' R U' R' U R' U R2",
        "R U R' y' R2 u' R U' R' U R' u R2",
        "y R2 F' R U R U' R' F' R U2 R' U2 R' F2 R2",
    )

    variants("H-perm",
        "R2 S2 R2 U' R2 S2 R2",
        "M2 U2 M2 U M2 U2 M2",
    )

    variants("Ja-perm",
        "L' U' L F L' U' L U L F' L2 U L",
        "y R' U L' U2 R U' R' U2 R L",
        "R U' L' U R' U2 L U' L' U2 L",
    )

    variants("Jb-perm",
        "R U2 R' U' R U2 L' U R' U' L",
        "r' F R F' r U2 R' U R U2 R'",
        "L' U R U' L U2 R' U R U2 R'",
    )

    variants("Na-perm",
        "F' R U R' U' R' F R2 F U' R' U' R U F' R'",
        "R F U' R' U R U F' R2 F' R U R U' R' F",
        "r' D r U2 r' D r U2 r' D r U2 r' D r U2 r' D r",
    )

    variants("Nb-perm",
        "r' D' F r U' r' F' D r2 U r' U' r' F r F'",
        "R' U L' U2 R U' L R' U L' U2 R U' L",
        "R' U R U' R' F' U' F R U R' U' R U' f R f'",
    )

    variants("Ra-perm",
        "y R U R' F' R U2 R' U2 R' F R U R U2 R'",
        "L U2 L' U2 L F' L' U' L U L F L2",
        "y R U' R' U' R U R' U R' D' R U' R' D R2 U R'",
    )

    variants("Rb-perm",
        "R' U2 R U2 R' F R U R' U' R' F' R2",
        "R' U2 R' D' R U' R' D R U R U' R' U' R",
        "y R' U R U R' U' R' D' R U R' D R U2 R",
    )

    variants("T-perm",
        "l b d' L' U' F U2 L' U' L' U L U' f' S M r u E U' R'",
        "R U R' U' R' F R2 U' R' U F' L' U L",
        "R2 u R2 u' R2 F2 u' F2 u F2",
    )

    variants("Ua-perm",
        "R U R' U R' U' R2 U' R' U R' U R",
        "y R2 U' S' U2 S U' R2",
    )

    variants("Ub-perm",
        "R' U R' U' R' U' R' U R U R2",
    )

    variants("V-perm",
        "R' U R' U' R D' R' D R' U D' R2 U' R2 D R2",
        "R' U R U' R' f' U' R U2 R' U' R U' R' f R",
        "y R U' R U R' D R D' R U' D R2 U R2 D' R2",
    )

    variants("Y-perm",
        "F R' F R2 U' R' U' R U R' F' R U R' U' F'",
        "R2 U' R2 U' R2 U F U F' R2 F U' F'",
        "F R' F' R U R U' R2 U' R U R f' U' f",
    )

    variants("Z-perm",
        "M' U' M2 U' M2 U' M' U2 M2",
        "M2 U M2 U M' U2 M2 U2 M'",
        "y M2 U' M2 U' M' U2 M2 U2 M'",
    )
}
