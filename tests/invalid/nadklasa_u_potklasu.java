// nadklasa se ne pretvara u potklasu
class P {
    public static void main(String[] args) {
        B b = new A();
    }
}
class A { }
class B extends A { }
