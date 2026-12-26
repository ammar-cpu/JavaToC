// private metoda se ne nasledjuje
class P {
    public static void main(String[] args) {
        new A().g(new B());
    }
}
class A {
    private void f() { }
    void g(B b) { b.f(); }
}
class B extends A { }
