package defualt;

class Countdown implements Runnable{
	private int start;

	public Countdown(int start) {
		super();
		this.start = start;
	}

	public void run() {
		try {

			for(int i = start; i >= 0; i--) {
				System.out.print(Thread.currentThread().getName() + " : " + i);
				Thread.sleep(1000);
			}
		} catch (InterruptedException ex) {
			ex.printStackTrace();
		}
	}
}

public class SleepThread {
	public static void main(String [] args) {
		Thread thread1 = new Thread(new Countdown(5),"\nThread1");
		
		thread1.start();
	}
}
