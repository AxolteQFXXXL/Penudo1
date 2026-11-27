import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class LaPasteleria {

    void main(){
        Pasteleria AxelRico = new Pasteleria(29);
        Horno hA = new Horno(AxelRico, 'a');
        Horno hB = new Horno(AxelRico, 'b');
        Horno hC = new Horno(AxelRico, 'c');
        Brazo cajador = new Brazo(AxelRico);
        Thread[] hilos = new Thread[7];

        hilos[4] = new Thread(hA, "horno a");
        hilos[1] = new Thread(hB, "horno b");
        hilos[6] = new Thread(hC, "horno c");
        hilos[0] = new Thread(cajador, "cajador AxelRico.SA");
        hilos[2] = new Thread(new Robot(AxelRico), "robot 1");
        hilos[3] = new Thread(new Robot(AxelRico), "robot 2");
        hilos[5] = new Thread(new Robot(AxelRico), "robot 3");

        for(Thread t: hilos) t.start();

    }

    public class Pastel{
        private int peso;
        private char tipo;

        public Pastel(char type){
            this.tipo=type;
            this.inicializar(type);
        }
        private void inicializar(char type){
            switch (type) {
                case 'a': this.peso=3;
                    break;
                case 'b': this.peso=5;
                    break;
                case 'c': this.peso=7;
                    break;
            
                default: this.peso=4;
                    break;
            }
        }

        public int getPeso(){ return this.peso;}
    }
    
    private class Pasteleria{
        private Lock areaLlenado = new ReentrantLock(true);
        private Condition hayPastel = areaLlenado.newCondition();
        private Lock usoCaja = new ReentrantLock(true);
        private Condition estaLlena = usoCaja.newCondition();
        private Condition estaVacia = usoCaja.newCondition();
        private final BlockingQueue<Pastel> mostrador = new LinkedBlockingQueue<>();
        private int pesoMaximo;
        private int pesoAct=0;
        private boolean avanzar = true;

        public Pasteleria(int pesoMax){this.pesoMaximo=pesoMax;}
        
        public void generarPastelA() throws InterruptedException{
            areaLlenado.lock();
            mostrador.put(new Pastel('a'));
            hayPastel.signal();
            areaLlenado.unlock();
        }
        public void generarPastelB() throws InterruptedException{
            areaLlenado.lock();
            mostrador.put(new Pastel('b'));
            hayPastel.signal();
            areaLlenado.unlock();
        }
        public void generarPastelC() throws InterruptedException{
            areaLlenado.lock();
            mostrador.put(new Pastel('c'));
            hayPastel.signal();
            areaLlenado.unlock();
        }

        public void tomarPastel(Robot r){
            areaLlenado.lock();

            try{
                while(mostrador.isEmpty()) this.hayPastel.await();

                r.setPesoPastel(((Pastel) mostrador.take()).getPeso());
            }catch(InterruptedException e){e.printStackTrace();}
            finally{ areaLlenado.unlock();}

        }

        public void soltarPastel(Robot r){
            usoCaja.lock();

            try{
                while(!avanzar || r.getPesoPastel()+this.pesoAct >= pesoMaximo) estaVacia.await();

                this.pesoAct+= r.getPesoPastel();
                
            }catch(InterruptedException e){e.printStackTrace();}
            finally{
                /*
                 */

                if(this.pesoAct+3 >=pesoMaximo ||
                    this.pesoAct+5 >= pesoMaximo ||
                    this.pesoAct>=pesoMaximo) {
                        this.avanzar=false;
                        this.estaLlena.signal();
                    }
                
                usoCaja.unlock();
            }
        }

        public void retirarCaja(){
            usoCaja.lock();
            try{
                while(avanzar) this.estaLlena.await();
                
                this.aviso();
            }catch(InterruptedException e){e.printStackTrace();}
            finally{ usoCaja.unlock();}

        }
        public void reponerCaja(){
            usoCaja.lock();
            
                this.pesoAct=0;
                this.avanzar=true;
                this.aviso2();
                this.estaVacia.signalAll();
            
            usoCaja.unlock();
            
        }

        private void aviso(){System.out.println(Thread.currentThread().getName()+" se esta llevando la caja.");}
        private void aviso2(){System.out.println(Thread.currentThread().getName()+" ha repuesto una nueva caja.");}



    }

    private class Robot implements Runnable{
        private Pasteleria pas;
        private int temp, pila = 20;
        public Robot(Pasteleria p){this.pas=p;}

        public void setPesoPastel(int Peso){ this.temp=Peso;}
        public int getPesoPastel(){return this.temp;}


        public void run(){
            try{
                while(pila>0){
                    pas.tomarPastel(this);
                    System.out.println(Thread.currentThread().getName()+" ha tomado un pastel, peso: "+temp);
                    pas.soltarPastel(this);
                    pila--;
                    Thread.sleep(700);
                }
            }catch(InterruptedException e){e.printStackTrace();}

        }
    }

    private class Brazo implements Runnable{
        private Pasteleria pas;
        private int pila = 20;
        public Brazo(Pasteleria p){this.pas=p;}

        public void run(){
            try{
                while(pila>0){
                    pas.retirarCaja();
                    Thread.sleep(600);
                    pas.reponerCaja();
                    pila--;
                    Thread.sleep(300);
                }
            }catch(InterruptedException e){e.printStackTrace();}
        }
    }

    private class Horno implements Runnable{
        private Pasteleria pas;
        private int pila = 20;
        private char tipo;
        public Horno(Pasteleria pas, char type){ this.pas=pas; this.tipo=type;}

        public void run(){
            try{
                if(tipo == 'a'){
                    while(pila>0){
                        pas.generarPastelA();
                        pila--;
                        Thread.sleep(800);
                    }
                }
                if(tipo == 'b'){
                    while(pila>0){
                        pas.generarPastelB();
                        pila--;
                        Thread.sleep(800);
                    }
                }
                if(tipo == 'c'){
                    while(pila>0){
                        pas.generarPastelC();
                        pila--;
                        Thread.sleep(800);
                    }
                }
            }catch(InterruptedException e){e.printStackTrace();}
            
        }
    }
}
