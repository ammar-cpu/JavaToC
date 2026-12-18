// Merenje: virtuelni pozivi nad mnogo objekata.
// 300000 oblika tri vrste u ulancanoj listi, pa 600 prolaza sa po dva virtuelna poziva po obliku
// (360 miliona poziva). Kod tri vrste objekata poziv ne moze da se razresi unapred.
class VirtuelniPozivi {
    public static void main(String[] args) {
        int n = 300000;
        Cvor prvi = null;
        for (int i = 0; i < n; i++) {
            Oblik o;
            int vrsta = i % 3;
            if (vrsta == 0) {
                o = new Krug(1 + i % 7);
            } else if (vrsta == 1) {
                o = new Pravougaonik(1 + i % 5, 2 + i % 3);
            } else {
                o = new Kvadrat(1 + i % 4);
            }
            prvi = new Cvor(o, prvi);
        }

        double povrsina = 0;
        int strane = 0;
        for (int prolaz = 0; prolaz < 600; prolaz++) {
            for (Cvor c = prvi; c != null; c = c.sledeci) {
                povrsina += c.oblik.povrsina();
                strane += c.oblik.strane();
            }
        }
        System.out.println("povrsina: " + povrsina);
        System.out.println("strane: " + strane);
    }
}

class Oblik {
    double povrsina() {
        return 0;
    }

    int strane() {
        return 0;
    }
}

class Krug extends Oblik {
    double r;

    Krug(double r) {
        this.r = r;
    }

    double povrsina() {
        return 3.14159 * r * r;
    }

    int strane() {
        return 1;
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

    int strane() {
        return 4;
    }
}

class Kvadrat extends Pravougaonik {
    Kvadrat(double a) {
        super(a, a);
    }

    int strane() {
        return 5;
    }
}

class Cvor {
    Oblik oblik;
    Cvor sledeci;

    Cvor(Oblik oblik, Cvor sledeci) {
        this.oblik = oblik;
        this.sledeci = sledeci;
    }
}