package pbb_project2;
public class Stack {
	private Object[] elements;
	private int top;
	
	public Stack(int capacity) {
		elements = new Object[capacity];
		top = -1;
	}
	
	public void Push(Object data) {
		if(!isFull()) {
			top++;
			elements[top] = data;
		}
	}
	
	public Object Pop() {
		if(!isEmpty()) {
			Object temp = elements[top];
			elements[top] = null;
			top--;
			return temp;
		}
		return null;
	}
	
	public Object Peek() {
		if(!isEmpty()) {
			return elements[top];
		}
		return null;
	}
	
	public boolean isFull() {
		return (elements.length == top + 1);
	}
	
	// FIX: it used to allocate a brand new array on every call when empty (very slow)
	public boolean isEmpty() {
		return top == -1;
	}
	
	public int Size() {
		return (top + 1);
	}
}
