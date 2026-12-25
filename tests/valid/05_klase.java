// Klase bez nasledjivanja: polja, konstruktori, this, new, instance metode, null.
class Klase {
    public static void main(String[] args) {
        Brojac b = new Brojac(10);
        System.out.println(b.dohvati());
        b.uvecaj();
        b.uvecaj();
        System.out.println(b.dohvati());

        b.vrednost = 100;
        b.vrednost += 5;
        b.vrednost++;
        System.out.println(b.vrednost);

        Brojac isti = b;
        isti.uvecajZa(4);
        System.out.println(b.dohvati());
        System.out.println(isti == b);
        System.out.println(b.isti(isti));
        System.out.println(new Brojac(1) != b);
        System.out.println(new Brojac(3).dohvati());

        // stara vrednost polja se cita pre poziva, kao u Javi
        b.vrednost = 10;
        b.vrednost += b.pomeri();
        System.out.println(b.vrednost);

        Tacka t = new Tacka();
        System.out.println(t.x);
        System.out.println(t.postavljena);
        System.out.println(t.sledeca == null);
        t.x = 1.5;
        t.y = t.x * 2;
        t.sledeca = new Tacka();
        t.sledeca.x = 7;
        System.out.println("t = (" + t.x + ", " + t.y + "), sledeca.x = " + t.sledeca.x);

        Racun r = new Racun(25);
        r.uplati(10);
        r.uplati(15);
        System.out.println(r.stanje());
        System.out.println(r.brojUplata);
        System.out.println(r.saKamatom());
        System.out.println(r.bogatiji(new Racun(0)));

        Cvor lista = new Cvor(1, new Cvor(2, new Cvor(3, null)));
        System.out.println(lista.zbir());
        System.out.println(lista.duzina());
        System.out.println(lista.sledeci.sledeci.vrednost);
        lista.sledeci.vrednost = 20;
        System.out.println(lista.zbir());

        System.out.println(procitaj(napravi(7)));
        System.out.println(napravi(1).dohvati() + napravi(2).dohvati());
        Brojac nema = null;
        System.out.println(nema == null);
    }

    static Brojac napravi(int v) {
        System.out.print("[napravi " + v + "] ");
        return new Brojac(v);
    }

    static int procitaj(Brojac b) {
        return b.dohvati();
    }
}

class Brojac {
    int vrednost;

    Brojac(int pocetna) {
        postavi(pocetna);
    }

    private void postavi(int v) {
        vrednost = v;
    }

    int dohvati() {
        return vrednost;
    }

    void uvecaj() {
        vrednost++;
    }

    void uvecajZa(int n) {
        for (int i = 0; i < n; i++) uvecaj();
    }

    int pomeri() {
        vrednost += 1000;
        return 1;
    }

    boolean isti(Brojac drugi) {
        return this == drugi;
    }
}

class Tacka {
    double x;
    double y;
    boolean postavljena;
    Tacka sledeca;
}

class Racun {
    private int stanje = 50;
    int brojUplata;
    double kamata = 0.5;
    double duplaKamata = kamata * 2;

    Racun(int pocetno) {
        System.out.println("pre konstruktora: " + stanje + ", " + duplaKamata);
        stanje += pocetno;
    }

    void uplati(int iznos) {
        stanje += iznos;
        brojUplata++;
    }

    int stanje() {
        return stanje;
    }

    double saKamatom() {
        return stanje + stanje * kamata;
    }

    boolean bogatiji(Racun drugi) {
        return stanje > drugi.stanje;
    }
}

class Cvor {
    int vrednost;
    Cvor sledeci;

    Cvor(int vrednost, Cvor sledeci) {
        this.vrednost = vrednost;
        this.sledeci = sledeci;
    }

    int zbir() {
        int s = 0;
        Cvor c = this;
        while (c != null) {
            s += c.vrednost;
            c = c.sledeci;
        }
        return s;
    }

    int duzina() {
        if (sledeci == null) return 1;
        return 1 + sledeci.duzina();
    }
}