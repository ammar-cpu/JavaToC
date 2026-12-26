// == nad nepovezanim klasama
class P {
    public static void main(String[] args) {
        boolean b = new A() == new B();
    }
}
class A { }
class B { }
