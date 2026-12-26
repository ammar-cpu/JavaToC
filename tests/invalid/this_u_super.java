// objekat ne postoji pre super(...)
class P {
    public static void main(String[] args) { }
}
class A {
    A(int x) { }
}
class B extends A {
    int y;
    B() { super(y); }
}
