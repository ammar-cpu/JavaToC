// Mesani program: kalkulator sa stablom izraza, stekom i celobrojnom aritmetikom.
// Rekurzija kroz virtuelne pozive, preopterecene staticke metode, prelamanje int-a,
// celobrojno deljenje i ostatak negativnih brojeva, kast, kratko spajanje,
// break/continue i redosled izracunavanja kod dodele polju.
class Kalkulator {
    public static void main(String[] args) {
        // (3 + 4.5) * (10 - 2) / 4
        Izraz e = new Kolicnik(
                new Proizvod(new Zbir(new Broj(3), new Broj(4.5)), new Razlika(new Broj(10), new Broj(2))),
                new Broj(4));
        e.ispisi();
        System.out.println(" = " + e.vrednost());
        System.out.println("dubina: " + e.dubina() + ", cvorova: " + e.cvorova());

        Izraz s = new Stepen(new Broj(2), new Broj(10));
        s.ispisi();
        System.out.println(" = " + s.vrednost());
        Izraz s2 = new Stepen(new Broj(2), new Broj(-2));
        s2.ispisi();
        System.out.println(" = " + s2.vrednost());

        // stek: 3 4 + 5 * 2 -   ->   (3 + 4) * 5 - 2
        Stek st = new Stek();
        st.stavi(3);
        st.stavi(4);
        st.primeni(1);
        st.stavi(5.0);
        st.primeni(3);
        st.stavi(2);
        st.primeni(2);
        System.out.println("stek: " + st.vrh() + ", velicina " + st.velicina());
        st.primeni(1);
        System.out.println("primena na premalom steku: " + st.greske);

        System.out.println("-7 / 2 = " + (-7 / 2) + ", -7 % 2 = " + (-7 % 2) + ", 7 % -2 = " + (7 % -2));
        System.out.println("(int) -3.7 = " + (int) -3.7 + ", (int) 3.99 = " + (int) 3.99);
        System.out.println("(double) 7 / 2 = " + (double) 7 / 2 + ", (double) (7 / 2) = " + (double) (7 / 2));

        for (int n = 10; n <= 14; n++) {
            System.out.println(n + "! = " + faktorijel(n));
        }
        System.out.println("max + 1 = " + (2147483647 + 1));

        System.out.println("stepen(3, 4) = " + stepen(3, 4) + ", stepen(1.5, 3) = " + stepen(1.5, 3));
        System.out.println("koren(2) = " + koren(2) + ", koren(144) = " + koren(144.0));
        System.out.println("abs(-5) = " + abs(-5) + ", abs(-2.5) = " + abs(-2.5));
        System.out.println("nzd(1071, 462) = " + nzd(1071, 462));

        System.out.print("prosti do 50:");
        for (int i = 2; i < 50; i++) {
            if (i > 2 && i % 2 == 0) continue;
            if (!jeProst(i)) continue;
            System.out.print(" " + i);
        }
        System.out.println();

        int d = 0;
        if (d != 0 && 10 / d > 1) {
            System.out.println("ne sme");
        }
        if (d == 0 || 10 / d > 1) {
            System.out.println("kratko spajanje");
        }

        int prvi = 0;
        int k = 1;
        while (true) {
            k++;
            if (k * k > 500) {
                prvi = k;
                break;
            }
        }
        System.out.println("prvi k sa k*k > 500: " + prvi);

        // stara vrednost polja se cita pre poziva koji ga menja
        Brojac b = new Brojac();
        b.zbir = 10;
        b.zbir += b.sledeci();
        System.out.println("zbir: " + b.zbir + ", koraka: " + b.koraka);
        System.out.println("redosled: " + b.sledeci() + " " + b.sledeci() + " " + b.zbir);
    }

    static int faktorijel(int n) {
        int r = 1;
        for (int i = 2; i <= n; i++) {
            r = r * i;
        }
        return r;
    }

    static int stepen(int osnova, int n) {
        int r = 1;
        for (int i = 0; i < n; i++) {
            r = r * osnova;
        }
        return r;
    }

    static double stepen(double osnova, int n) {
        double r = 1;
        int m = n;
        if (n < 0) {
            m = -n;
        }
        for (int i = 0; i < m; i++) {
            r = r * osnova;
        }
        if (n < 0) {
            return 1 / r;
        }
        return r;
    }

    static int abs(int x) {
        if (x < 0) return -x;
        return x;
    }

    static double abs(double x) {
        if (x < 0) return -x;
        return x;
    }

    // Njutnov metod, staje kad se vrednost vise ne menja
    static double koren(double x) {
        double r = x;
        int koraci = 0;
        while (koraci < 100) {
            double novi = (r + x / r) / 2;
            if (abs(novi - r) < 0.000000000001) {
                r = novi;
                break;
            }
            r = novi;
            koraci++;
        }
        return r;
    }

    static int nzd(int a, int b) {
        if (b == 0) return a;
        return nzd(b, a % b);
    }

    static boolean jeProst(int n) {
        for (int d = 2; d * d <= n; d++) {
            if (n % d == 0) return false;
        }
        return true;
    }
}

class Izraz {
    double vrednost() {
        return 0;
    }

    int dubina() {
        return 1;
    }

    int cvorova() {
        return 1;
    }

    void ispisi() {
    }
}

class Broj extends Izraz {
    double v;
    boolean ceo;

    Broj(int v) {
        this.v = v;
        ceo = true;
    }

    Broj(double v) {
        this.v = v;
    }

    double vrednost() {
        return v;
    }

    void ispisi() {
        if (ceo) {
            System.out.print((int) v);
        } else {
            System.out.print(v);
        }
    }
}

class Binarni extends Izraz {
    Izraz levi;
    Izraz desni;

    Binarni(Izraz levi, Izraz desni) {
        this.levi = levi;
        this.desni = desni;
    }

    int dubina() {
        int l = levi.dubina();
        int d = desni.dubina();
        if (l > d) return 1 + l;
        return 1 + d;
    }

    int cvorova() {
        return 1 + levi.cvorova() + desni.cvorova();
    }

    void znak() {
        System.out.print(" ? ");
    }

    void ispisi() {
        System.out.print("(");
        levi.ispisi();
        znak();
        desni.ispisi();
        System.out.print(")");
    }
}

class Zbir extends Binarni {
    Zbir(Izraz levi, Izraz desni) {
        super(levi, desni);
    }

    double vrednost() {
        return levi.vrednost() + desni.vrednost();
    }

    void znak() {
        System.out.print(" + ");
    }
}

class Razlika extends Binarni {
    Razlika(Izraz levi, Izraz desni) {
        super(levi, desni);
    }

    double vrednost() {
        return levi.vrednost() - desni.vrednost();
    }

    void znak() {
        System.out.print(" - ");
    }
}

class Proizvod extends Binarni {
    Proizvod(Izraz levi, Izraz desni) {
        super(levi, desni);
    }

    double vrednost() {
        return levi.vrednost() * desni.vrednost();
    }

    void znak() {
        System.out.print(" * ");
    }
}

class Kolicnik extends Binarni {
    Kolicnik(Izraz levi, Izraz desni) {
        super(levi, desni);
    }

    double vrednost() {
        return levi.vrednost() / desni.vrednost();
    }

    void znak() {
        System.out.print(" / ");
    }
}

class Stepen extends Binarni {
    Stepen(Izraz osnova, Izraz izlozilac) {
        super(osnova, izlozilac);
    }

    double vrednost() {
        return Kalkulator.stepen(levi.vrednost(), (int) desni.vrednost());
    }

    void znak() {
        System.out.print(" ^ ");
    }

    // osnova i izlozilac su listovi, pa je dubina uvek 2
    int dubina() {
        return 2;
    }
}

class Element {
    double vrednost;
    Element ispod;

    Element(double vrednost, Element ispod) {
        this.vrednost = vrednost;
        this.ispod = ispod;
    }
}

class Stek {
    private Element vrh;
    private int velicina;
    int greske;

    void stavi(double x) {
        vrh = new Element(x, vrh);
        velicina++;
    }

    void stavi(int x) {
        System.out.print("[int " + x + "] ");
        stavi((double) x);
    }

    double skini() {
        double x = vrh.vrednost;
        vrh = vrh.ispod;
        velicina--;
        return x;
    }

    double vrh() {
        return vrh.vrednost;
    }

    int velicina() {
        return velicina;
    }

    // 1 sabiranje, 2 oduzimanje, 3 mnozenje; drugi operand je na vrhu
    void primeni(int op) {
        if (velicina < 2) {
            greske++;
            return;
        }
        double b = skini();
        double a = skini();
        if (op == 1) {
            stavi(a + b);
        } else if (op == 2) {
            stavi(a - b);
        } else {
            stavi(a * b);
        }
    }
}

class Brojac {
    int zbir;
    int koraka;

    int sledeci() {
        koraka++;
        zbir += 100;
        return koraka;
    }
}