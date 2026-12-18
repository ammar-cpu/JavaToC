// Nasledjivanje: polja roditelja, super(...), redefinisanje, super.m(), upcast.
class Nasledjivanje {
    public static void main(String[] args) {
        // konstruktor roditelja poziva opisi(), a ona povrsina() deteta,
        // pre nego sto su polja deteta inicijalizovana (zato 0.0)
        Oblik o = new Pravougaonik(1, 2, 3);
        o.opisi();
        System.out.println(o.strane());

        Oblik k = new Kvadrat(2, 5);
        k.opisi();
        System.out.println(k.strane());

        Kvadrat kv = new Kvadrat(3, 2);
        kv.opisi();
        Pravougaonik p = kv;
        System.out.println(p.povrsina() + " " + p.a + " " + p.b + " " + p.id);
        System.out.println(p.obim());
        System.out.println(kv.obim());
        Pravougaonik pp = new Pravougaonik(7, 1, 2);
        System.out.println(pp.obim());
        System.out.println(ukupno(o, k));
        System.out.println(ukupno(kv, new Krug(4, 1)));

        Oblik isti = p;
        System.out.println(isti == kv);
        System.out.println(isti != o);

        o.sledeci = new Krug(5, 2);
        o.sledeci.sledeci = kv;
        System.out.println(o.sledeci.povrsina() + o.sledeci.sledeci.povrsina());

        Oblik prazan = new Oblik(6);
        System.out.println(prazan.povrsina());

        // podrazumevani konstruktori kroz tri nivoa, inicijalizatori svakog nivoa
        C c = new C();
        System.out.println(c.a + " " + c.b + " " + c.c);

        // private metoda se ne nasledjuje, pa B.tajna nije redefinisanje A.tajna
        B b = new B();
        System.out.println(b.otkrij());
        System.out.println(b.ime());
        A a = b;
        System.out.println(a.ime());
    }

    static double ukupno(Oblik x, Oblik y) {
        return x.povrsina() + y.povrsina();
    }
}

class Oblik {
    int id;
    Oblik sledeci;

    Oblik(int id) {
        this.id = id;
        System.out.print("Oblik(" + id + ") ");
        opisi();
    }

    double povrsina() {
        return 0;
    }

    int strane() {
        return 0;
    }

    void opisi() {
        System.out.println("oblik " + id + ", povrsina " + povrsina());
    }
}

class Pravougaonik extends Oblik {
    double a;
    double b = 1;

    Pravougaonik(int id, double a, double b) {
        super(id);
        this.a = a;
        this.b = b;
    }

    double povrsina() {
        return a * b;
    }

    int strane() {
        return 4;
    }

    double obim() {
        return 2 * (a + b);
    }
}

class Kvadrat extends Pravougaonik {
    Kvadrat(int id, double a) {
        super(id, a, a);
    }

    void opisi() {
        System.out.print("kvadrat: ");
        super.opisi();
    }

    double obim() {
        return 4 * a;
    }
}

class Krug extends Oblik {
    double r;

    Krug(int id, double r) {
        super(id);
        this.r = r;
    }

    double povrsina() {
        return 3 * r * r + super.povrsina();
    }
}

class A {
    int a = 1;

    private int tajna() {
        return 1;
    }

    int otkrij() {
        return tajna();
    }

    int ime() {
        return 10;
    }
}

class B extends A {
    int b = a + 1;

    private int tajna() {
        return 2;
    }

    int ime() {
        return 20 + tajna();
    }
}

class C extends B {
    int c = b * 10;
}