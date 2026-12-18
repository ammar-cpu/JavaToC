// Mesani program: banka sa vise vrsta racuna.
// private polja, preoptereceni konstruktori i metode, redefinisanje sa super.m(),
// fabricka metoda sa upcast-om, pretraga sa null i redosled izracunavanja u ispisu.
class Banka {
    public static void main(String[] args) {
        Filijala f = new Filijala(100);
        Racun obican = f.otvori(0, 500);
        Racun tekuci = f.otvori(1, 200);
        Racun stedni = f.otvori(2, 1000);
        f.otvori(1);

        f.ispisi();

        System.out.println("isplata 300 sa obicnog: " + obican.isplati(300));
        System.out.println("isplata 300 sa obicnog: " + obican.isplati(300));
        System.out.println("isplata 350 sa tekuceg: " + tekuci.isplati(350));
        System.out.println("isplata 100 sa tekuceg: " + tekuci.isplati(100));
        for (int i = 1; i <= 3; i++) {
            System.out.println("isplata " + i + " sa stednog: " + stedni.isplati(50));
        }

        // prenos menja stanje pre nego sto se procita, jer Java racuna sleva nadesno
        System.out.println("prenos: " + f.prenesi(100, 101, 120) + ", stanje 101: " + f.nadji(101).stanje());
        System.out.println("prenos sa nepostojeceg: " + f.prenesi(999, 101, 1));
        System.out.println("prenos na nepostojeci: " + f.prenesi(100, 999, 1));
        System.out.println("prenos previse: " + f.prenesi(100, 101, 10000));

        obican.uplati(25.5);
        obican.uplati(10, 3);
        stedni.uplati(1);

        System.out.println("--- pre obracuna ---");
        f.ispisi();
        f.obracunajMesec();
        System.out.println("--- posle obracuna ---");
        f.ispisi();

        System.out.println("isplata sa stednog posle obracuna: " + stedni.isplati(10));
        System.out.println("ukupno u filijali: " + f.ukupno());
        System.out.print("najbogatiji: ");
        f.najbogatiji().opisi();
        System.out.println("transakcija ukupno: " + f.brojTransakcija());
        System.out.println("nadji 103 == null: " + (f.nadji(103) == null));
        System.out.println("nadji 104 == null: " + (f.nadji(104) == null));
        System.out.println("isti racun: " + (f.nadji(101) == tekuci));
    }
}

class Racun {
    private int broj;
    private double stanje;
    int brojTransakcija;

    Racun(int broj) {
        this.broj = broj;
    }

    Racun(int broj, double pocetno) {
        this.broj = broj;
        stanje = pocetno;
    }

    int broj() {
        return broj;
    }

    double stanje() {
        return stanje;
    }

    // jedino mesto gde se stanje menja; potklase ne vide private polje
    void promeniStanje(double iznos) {
        stanje += iznos;
        brojTransakcija++;
    }

    void uplati(double iznos) {
        promeniStanje(iznos);
    }

    void uplati(int iznos, int puta) {
        for (int i = 0; i < puta; i++) {
            uplati(iznos);
        }
    }

    boolean isplati(double iznos) {
        if (iznos > stanje) {
            return false;
        }
        promeniStanje(-iznos);
        return true;
    }

    void mesecniObracun() {
    }

    void vrsta() {
        System.out.print("obican");
    }

    void opisi() {
        System.out.print("#" + broj + " ");
        vrsta();
        System.out.println(": " + stanje + " (" + brojTransakcija + " transakcija)");
    }
}

class TekuciRacun extends Racun {
    double dozvoljeniMinus = 300;

    TekuciRacun(int broj) {
        super(broj);
    }

    TekuciRacun(int broj, double pocetno) {
        super(broj, pocetno);
    }

    boolean isplati(double iznos) {
        if (stanje() - iznos < -dozvoljeniMinus) {
            return false;
        }
        promeniStanje(-iznos);
        return true;
    }

    // kamata na minus: 10%
    void mesecniObracun() {
        if (stanje() < 0) {
            promeniStanje(stanje() * 0.1);
        }
    }

    void vrsta() {
        System.out.print("tekuci");
    }
}

class StedniRacun extends Racun {
    private double kamata;
    private int isplateOvogMeseca;

    StedniRacun(int broj, double pocetno, double kamata) {
        super(broj, pocetno);
        this.kamata = kamata;
    }

    // najvise dve isplate mesecno
    boolean isplati(double iznos) {
        if (isplateOvogMeseca >= 2) {
            return false;
        }
        boolean ok = super.isplati(iznos);
        if (ok) {
            isplateOvogMeseca++;
        }
        return ok;
    }

    void mesecniObracun() {
        uplati(stanje() * kamata);
        isplateOvogMeseca = 0;
    }

    void vrsta() {
        System.out.print("stedni (");
        super.vrsta();
        System.out.print(")");
    }
}

class Cvor {
    Racun racun;
    Cvor sledeci;

    Cvor(Racun racun, Cvor sledeci) {
        this.racun = racun;
        this.sledeci = sledeci;
    }
}

class Filijala {
    private Cvor prvi;
    private Cvor poslednji;
    private int sledeciBroj;

    Filijala(int prviBroj) {
        sledeciBroj = prviBroj;
    }

    // 0 obican, 1 tekuci, 2 stedni
    Racun otvori(int vrsta, double pocetno) {
        Racun r;
        if (vrsta == 1) {
            r = new TekuciRacun(sledeciBroj, pocetno);
        } else if (vrsta == 2) {
            r = new StedniRacun(sledeciBroj, pocetno, 0.02);
        } else {
            r = new Racun(sledeciBroj, pocetno);
        }
        sledeciBroj++;
        dodaj(r);
        return r;
    }

    Racun otvori(int vrsta) {
        Racun r;
        if (vrsta == 1) {
            r = new TekuciRacun(sledeciBroj);
        } else {
            r = new Racun(sledeciBroj);
        }
        sledeciBroj++;
        dodaj(r);
        return r;
    }

    private void dodaj(Racun r) {
        Cvor c = new Cvor(r, null);
        if (prvi == null) {
            prvi = c;
        } else {
            poslednji.sledeci = c;
        }
        poslednji = c;
    }

    Racun nadji(int broj) {
        for (Cvor c = prvi; c != null; c = c.sledeci) {
            if (c.racun.broj() == broj) {
                return c.racun;
            }
        }
        return null;
    }

    boolean prenesi(int sa, int na, double iznos) {
        Racun izvor = nadji(sa);
        Racun cilj = nadji(na);
        if (izvor == null || cilj == null) {
            return false;
        }
        if (!izvor.isplati(iznos)) {
            return false;
        }
        cilj.uplati(iznos);
        return true;
    }

    void obracunajMesec() {
        for (Cvor c = prvi; c != null; c = c.sledeci) {
            c.racun.mesecniObracun();
        }
    }

    double ukupno() {
        double s = 0;
        for (Cvor c = prvi; c != null; c = c.sledeci) {
            s += c.racun.stanje();
        }
        return s;
    }

    int brojTransakcija() {
        int n = 0;
        for (Cvor c = prvi; c != null; c = c.sledeci) {
            n += c.racun.brojTransakcija;
        }
        return n;
    }

    Racun najbogatiji() {
        Racun naj = prvi.racun;
        for (Cvor c = prvi.sledeci; c != null; c = c.sledeci) {
            if (c.racun.stanje() > naj.stanje()) {
                naj = c.racun;
            }
        }
        return naj;
    }

    void ispisi() {
        for (Cvor c = prvi; c != null; c = c.sledeci) {
            c.racun.opisi();
        }
    }
}