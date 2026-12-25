// Test parsera za deklaracije: klase, polja, konstruktori, metode i main.
// Tela su prazna dok ne postoje naredbe.
class Deklaracije {
    public static void main(String[] args) { }
}

class A {
    int x;
    private double y = 1;
    public boolean b;
    B veza;

    A() { }
    public A(int x, double y) { { } }

    void f() { }
    private static void g(int a, B b, boolean c) { }
}

class B extends A { }
