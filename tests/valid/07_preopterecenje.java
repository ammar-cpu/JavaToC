// Preopterecivanje (overloading) metoda i konstruktora.
class Preopterecenje {
    public static void main(String[] args) {
        // vise konstruktora
        Racun r = new Racun();
        Racun r2 = new Racun(100);
        Racun r3 = new Racun(50, 0.1);
        System.out.println(r.stanje + " " + r2.stanje + " " + r3.stanje + " " + r3.kamata);

        // instance metode istog imena
        r.uplati(10);
        r.uplati(2.5);
        r.uplati(3, 4);
        System.out.println(r.stanje);

        // staticke: bira se najspecificnija
        System.out.println(zbir(1, 2));
        System.out.println(zbir(1.5, 2));
        System.out.println(zbir(1, 2, 3));

        ispisi(5);
        ispisi(5.0);
        ispisi(true);
        ispisi(r2);
        ispisi(null);

        // izbor po statickom tipu argumenta, ne po stvarnom objektu
        Pas p = new Pas(3);
        Zivotinja z = p;
        opis(p);
        opis(z);

        // redefinisane preopterecene metode: svaka ima svoj slot u vtable-u
        z.zvuk();
        z.zvuk(2);
        Zivotinja m = new Macka();
        m.zvuk();
        m.zvuk(3);

        // Pas dodaje zvuk(double); za int argument je zvuk(int) najspecificnija
        p.zvuk(2);
        p.zvuk(1.5);
        System.out.println(z.noge + " " + m.noge + " " + p.godine);
    }

    static int zbir(int a, int b) {
        return a + b;
    }

    static double zbir(double a, double b) {
        return a + b + 0.5;
    }

    static int zbir(int a, int b, int c) {
        return a + b + c;
    }

    static void ispisi(int x) {
        System.out.println("int " + x);
    }

    static void ispisi(double x) {
        System.out.println("double " + x);
    }

    static void ispisi(boolean x) {
        System.out.println("boolean " + x);
    }

    static void ispisi(Racun x) {
        System.out.println("racun " + (x == null));
    }

    static void opis(Zivotinja z) {
        System.out.println("zivotinja sa " + z.noge + " noge");
    }

    static void opis(Pas p) {
        System.out.println("pas star " + p.godine);
    }
}

class Racun {
    int stanje;
    double kamata;

    Racun() {
        stanje = 1;
    }

    Racun(int pocetno) {
        stanje = pocetno;
    }

    Racun(int pocetno, double kamata) {
        stanje = pocetno;
        this.kamata = kamata;
    }

    void uplati(int iznos) {
        stanje += iznos;
    }

    void uplati(double iznos) {
        stanje += (int) (iznos * 10);
    }

    void uplati(int puta, int iznos) {
        for (int i = 0; i < puta; i++) uplati(iznos);
    }
}

class Zivotinja {
    int noge;

    Zivotinja() {
        noge = 2;
    }

    Zivotinja(int noge) {
        this.noge = noge;
    }

    void zvuk() {
        System.out.println("...");
    }

    void zvuk(int puta) {
        for (int i = 0; i < puta; i++) zvuk();
    }
}

class Pas extends Zivotinja {
    int godine;

    Pas(int godine) {
        super(4);
        this.godine = godine;
    }

    void zvuk() {
        System.out.println("av");
    }

    void zvuk(int puta) {
        System.out.print(puta + "x ");
        super.zvuk(puta);
    }

    void zvuk(double jacina) {
        System.out.println("AV " + jacina);
    }
}

class Macka extends Zivotinja {
    void zvuk() {
        System.out.println("mjau");
    }
}