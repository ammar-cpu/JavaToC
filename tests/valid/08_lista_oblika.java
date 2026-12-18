// Mesani program: hijerarhija oblika u ulancanoj listi.
// Nasledjivanje, redefinisanje, super.m(), preopterecivanje, null, sortiranje i brisanje iz liste.
class ListaOblika {
    public static void main(String[] args) {
        Lista lista = new Lista();
        lista.dodaj(new Krug(1.5));
        lista.dodaj(new Pravougaonik(2, 3));
        lista.dodaj(new Kvadrat(2.5));
        lista.dodaj(new Krug());
        lista.dodaj(new Pravougaonik(1, 10), 2);
        lista.dodaj(new Trougao(3, 4, 5));
        lista.dodaj(new Trougao(2, 2, 3));

        System.out.println("broj oblika: " + lista.velicina());
        lista.ispisi();
        System.out.println("ukupna povrsina: " + lista.ukupnaPovrsina());
        System.out.println("ukupni obim: " + lista.ukupniObim());

        Oblik najveci = lista.najveci();
        System.out.print("najveci: ");
        najveci.opisi();
        System.out.println("krugova: " + lista.prebroj(0) + ", trouglova: " + lista.prebroj(3)
                + ", cetvorouglova: " + lista.prebroj(4));

        // isti objekat je dodat dva puta (pozicije 5 i 6)
        System.out.println("isti objekat: " + (lista.uzmi(5) == lista.uzmi(6)));
        System.out.println("razliciti: " + (lista.uzmi(1) != lista.uzmi(2)));
        System.out.println("van liste: " + (lista.uzmi(100) == null));

        lista.sortiraj();
        System.out.println("posle sortiranja:");
        lista.ispisi();

        lista.ukloniManjeOd(5.0);
        System.out.println("posle brisanja malih: " + lista.velicina());
        lista.ispisi();

        lista.ukloniManjeOd(1000);
        System.out.println("prazna: " + lista.velicina() + " " + (lista.najveci() == null));
        System.out.println("povrsina prazne: " + lista.ukupnaPovrsina());
    }
}

class Mat {
    static double koren(double x) {
        if (x <= 0) return 0;
        double r = x;
        for (int i = 0; i < 30; i++) {
            r = (r + x / r) / 2;
        }
        return r;
    }

    static double max(double a, double b) {
        if (a > b) return a;
        return b;
    }

    static int max(int a, int b) {
        if (a > b) return a;
        return b;
    }
}

class Oblik {
    int id;

    double povrsina() {
        return 0;
    }

    double obim() {
        return 0;
    }

    int strane() {
        return 0;
    }

    void ime() {
        System.out.print("oblik");
    }

    void opisi() {
        System.out.print("#" + id + " ");
        ime();
        System.out.println(" povrsina=" + povrsina() + " obim=" + obim());
    }
}

class Krug extends Oblik {
    double r;
    double pi = 3.14159;

    Krug() {
        r = 1;
    }

    Krug(double r) {
        this.r = r;
    }

    double povrsina() {
        return pi * r * r;
    }

    double obim() {
        return 2 * pi * r;
    }

    void ime() {
        System.out.print("krug r=" + r);
    }
}

class Pravougaonik extends Oblik {
    double a;
    double b;

    Pravougaonik(double a, double b) {
        this.a = a;
        this.b = b;
    }

    double povrsina() {
        return a * b;
    }

    double obim() {
        return 2 * (a + b);
    }

    int strane() {
        return 4;
    }

    void ime() {
        System.out.print("pravougaonik " + a + "x" + b);
    }
}

class Kvadrat extends Pravougaonik {
    Kvadrat(double a) {
        super(a, a);
    }

    void ime() {
        System.out.print("kvadrat (");
        super.ime();
        System.out.print(")");
    }
}

class Trougao extends Oblik {
    double a;
    double b;
    double c;

    Trougao(double a, double b, double c) {
        this.a = a;
        this.b = b;
        this.c = c;
    }

    double obim() {
        return a + b + c;
    }

    // Heronov obrazac
    double povrsina() {
        double s = obim() / 2;
        return Mat.koren(s * (s - a) * (s - b) * (s - c));
    }

    int strane() {
        return 3;
    }

    void ime() {
        System.out.print("trougao");
    }
}

class Cvor {
    Oblik oblik;
    Cvor sledeci;

    Cvor(Oblik oblik) {
        this.oblik = oblik;
    }
}

class Lista {
    private Cvor prvi;
    private Cvor poslednji;
    private int broj;
    private int dodato;

    void dodaj(Oblik o) {
        Cvor c = new Cvor(o);
        if (prvi == null) {
            prvi = c;
        } else {
            poslednji.sledeci = c;
        }
        poslednji = c;
        broj++;
        dodato++;
        o.id = dodato;
    }

    void dodaj(Oblik o, int puta) {
        for (int i = 0; i < puta; i++) {
            dodaj(o);
        }
    }

    int velicina() {
        return broj;
    }

    // pozicije pocinju od 1
    Oblik uzmi(int pozicija) {
        Cvor c = prvi;
        int i = 1;
        while (c != null) {
            if (i == pozicija) return c.oblik;
            c = c.sledeci;
            i++;
        }
        return null;
    }

    double ukupnaPovrsina() {
        double s = 0;
        for (Cvor c = prvi; c != null; c = c.sledeci) {
            s += c.oblik.povrsina();
        }
        return s;
    }

    double ukupniObim() {
        double s = 0;
        Cvor c = prvi;
        while (c != null) {
            s += c.oblik.obim();
            c = c.sledeci;
        }
        return s;
    }

    Oblik najveci() {
        Oblik naj = null;
        for (Cvor c = prvi; c != null; c = c.sledeci) {
            if (naj == null || c.oblik.povrsina() > naj.povrsina()) {
                naj = c.oblik;
            }
        }
        return naj;
    }

    int prebroj(int strane) {
        int n = 0;
        for (Cvor c = prvi; c != null; c = c.sledeci) {
            if (c.oblik.strane() != strane) continue;
            n++;
        }
        return n;
    }

    // bubble sort po povrsini; menjaju se oblici u cvorovima, ne cvorovi
    void sortiraj() {
        boolean menjano = true;
        while (menjano) {
            menjano = false;
            for (Cvor c = prvi; c != null && c.sledeci != null; c = c.sledeci) {
                if (c.oblik.povrsina() > c.sledeci.oblik.povrsina()) {
                    Oblik t = c.oblik;
                    c.oblik = c.sledeci.oblik;
                    c.sledeci.oblik = t;
                    menjano = true;
                }
            }
        }
    }

    void ukloniManjeOd(double granica) {
        while (prvi != null && prvi.oblik.povrsina() < granica) {
            prvi = prvi.sledeci;
            broj--;
        }
        if (prvi == null) {
            poslednji = null;
            return;
        }
        Cvor c = prvi;
        while (c.sledeci != null) {
            if (c.sledeci.oblik.povrsina() < granica) {
                c.sledeci = c.sledeci.sledeci;
                broj--;
            } else {
                c = c.sledeci;
            }
        }
        poslednji = c;
    }

    void ispisi() {
        int i = 1;
        for (Cvor c = prvi; c != null; c = c.sledeci) {
            System.out.print(i + ". ");
            c.oblik.opisi();
            i++;
        }
    }
}