// Test parsera za naredbe. Izrazi jos nemaju operatore.
class Naredbe {
    public static void main(String[] args) {
        int x = 1;
        double d;
        boolean b = true;
        A a = new A(2);
        x = 5;
        x += 2;
        x -= 1;
        x++;
        x--;
        d = 2.5;
        a.v = x;
        a.veza = new A(3);
        a.veza.v = 4;
        a.f(x, d);
        new A(1);
        new A(1).f(1, 2.0);
        A.g();
        System.out.println(x);
        System.out.println("tekst");
        System.out.print(b);
        System.out.println();
        if (b) x = 1;
        if (b) { x = 2; } else if (a.uslov()) x = 3; else { }
        while (b) { b = false; }
        for (int i = 0; b; i++) { continue; }
        for (;;) { break; }
        for (x = 0; b; x += 1) { }
        { int y = (x); }
        return;
    }
}

class A {
    int v;
    A veza;

    A(int v) { this.v = v; }

    void f(int p, double q) { return; }
    boolean uslov() { return true; }
    static void g() { }
}

class B extends A {
    B() { super(1); }

    int h() { return v; }
    void k() { super.f(1, 2.0); this.veza.v = 1; }
}
