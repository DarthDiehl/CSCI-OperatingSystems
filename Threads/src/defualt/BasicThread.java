package defualt;

class PrintChar implements Runnable{
	private char ch;
	private int times;

	public PrintChar(char ch, int times) {
		this.ch = ch;
		this.times = times;
	}

	@Override
	public void run() {
		for(int i = 0; i < times; i++) {
			System.out.print(ch + "\n");
		}
	}
}

class PrintNum implements Runnable{
	private int lastNum;

	public PrintNum(int lastNum) {
		this.lastNum = lastNum;
	}

	@Override
	public void run() {
		for(int i = 0; i < lastNum; i++) {
			System.out.print(" " + i);
		}
	}

public class BasicThread {

		public static void main(String[] args) {
			// TODO Auto-generated method stub
			Runnable task1 = new PrintChar('a',50);
			Runnable task2 = new PrintChar('b', 50);
			Runnable task3 = new PrintNum(50);
			
			// only allows executable objects
			Thread thread1 = new Thread(task1);
			Thread thread2 = new Thread(task2);
			Thread thread3 = new Thread(task3);
			
			thread1.start();
			thread2.start();
			thread3.start();
			
		}
	}
}