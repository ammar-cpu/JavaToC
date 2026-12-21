// static metoda ne redefinise instance metodu
class P {
    public static void main(String[] args) { }
}
class A {
    void f() { }
}
class B extends A {
    static void f() { }
}
