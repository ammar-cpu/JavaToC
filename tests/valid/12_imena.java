class Imena {
    public static void main(String[] args) {
        // C kljucne reci, imena iz zaglavlja i runtime-a su obicna imena u Javi
        int auto = 1; int signed = 2; int struct = 3; int NULL = 4; int main = 5;
        int darmar_t1 = 6; int x_ = 7; int _x = 8; int a__b = 9; int int32_t = 10;
        System.out.println(auto + signed + struct + NULL + main + darmar_t1 + x_ + _x + a__b + int32_t);

        // promenljiva sa imenom klase, pa jos jedna deklaracija tog tipa
        Tacka Tacka = new Tacka();
        Tacka druga = new Tacka();
        System.out.println(Tacka.x + druga.x);

        // metode sa imenima koja generator koristi za konstruktor i vtable
        Moj_Tip m = new Moj_Tip(1);
        Moj_Tip n = new Pod_Tip();
        System.out.println(m.vt() + " " + n.vt() + " " + m.vtable(n) + " " + n.init());

        // A.b__c i A__b.c, klase abs i typedef
        System.out.println(A.b__c() + A__b.c());
        abs a = new abs();
        typedef t = new typedef();
        System.out.println(a.x + t.darmar_vt + t.union);
        System.out.println(a.f(1) + a.f(m));
    }
}

class Tacka { int x = 1; }

class Moj_Tip {
    int vrednost_;
    Moj_Tip(int v) { vrednost_ = v; }
    int vt() { return vrednost_; }
    int vtable(Moj_Tip o) { return o.vrednost_ * 10; }
    int init() { return 100; }
}

class Pod_Tip extends Moj_Tip {
    Pod_Tip() { super(2); }
    int vt() { return 20; }
    int init() { return 200 + super.init(); }
}

class A { static int b__c() { return 1; } }
class A__b { static int c() { return 2; } }

class abs {
    int x = 3;
    int f(int a) { return a; }
    int f(Moj_Tip a) { return 1000; }
}

class typedef { int darmar_vt = 4; int union = 5; }
