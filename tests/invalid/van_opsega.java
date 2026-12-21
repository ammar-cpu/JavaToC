// promenljiva ne vazi posle svog bloka
class P {
    public static void main(String[] args) {
        { int x = 1; } x = 2;
    }
}
