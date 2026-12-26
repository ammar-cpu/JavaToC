// Merenje: mnogo kratkozivecih objekata.
// 50 krugova; u svakom se napravi lista od 50000 tacaka (100000 objekata), obradi i odbaci.
// JVM odbacene objekte skuplja, a generisani C ih nikad ne oslobadja (vidi docs/jezik.md),
// pa ovde razlika u memoriji treba da bude najveca.
class Alokacije {
    public static void main(String[] args) {
        int kontrola = 0;
        double najdalje = 0;
        for (int krug = 0; krug < 50; krug++) {
            Lista l = new Lista();
            for (int i = 0; i < 50000; i++) {
                l.dodaj(new Tacka(i % 1000 - 500, (i * 7 + krug) % 1000 - 500));
            }
            for (int prolaz = 0; prolaz < 60; prolaz++) {
                kontrola += l.zbir();
            }
            Tacka t = l.najdalja();
            double d = t.rastojanje();
            if (d > najdalje) {
                najdalje = d;
            }
        }
        System.out.println("kontrola: " + kontrola);
        System.out.println("najdalje: " + najdalje);
    }
}

class Tacka {
    int x;
    int y;

    Tacka(int x, int y) {
        this.x = x;
        this.y = y;
    }

    int kvadratRastojanja() {
        return x * x + y * y;
    }

    double rastojanje() {
        double k = kvadratRastojanja();
        double r = k;
        for (int i = 0; i < 40; i++) {
            if (r == 0) break;
            r = (r + k / r) / 2;
        }
        return r;
    }
}

class Cvor {
    Tacka tacka;
    Cvor sledeci;

    Cvor(Tacka tacka, Cvor sledeci) {
        this.tacka = tacka;
        this.sledeci = sledeci;
    }
}

class Lista {
    Cvor prvi;
    int broj;

    void dodaj(Tacka t) {
        prvi = new Cvor(t, prvi);
        broj++;
    }

    int zbir() {
        int s = 0;
        for (Cvor c = prvi; c != null; c = c.sledeci) {
            s += c.tacka.x * 31 + c.tacka.y;
        }
        return s;
    }

    Tacka najdalja() {
        Tacka naj = prvi.tacka;
        for (Cvor c = prvi.sledeci; c != null; c = c.sledeci) {
            if (c.tacka.kvadratRastojanja() > naj.kvadratRastojanja()) {
                naj = c.tacka;
            }
        }
        return naj;
    }
}