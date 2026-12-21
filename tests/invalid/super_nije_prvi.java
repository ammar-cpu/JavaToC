// super(...) mora biti prva naredba
class P {
    public static void main(String[] args) { }
}
class A { }
class B extends A {
    int x;
    B() { x = 1; super(); }
}
