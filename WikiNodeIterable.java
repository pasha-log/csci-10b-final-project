import java.util.*;
import org.jsoup.nodes.Node;

/**
 * 
 * This class makes it possible to iterate through nodes of DOM tree using a
 * stack.
 * The stack is used to keep track of the nodes that we have yet to visit.
 * When we visit a node, we add its children to the stack in reverse order, so
 * that we visit the leftmost child first.
 * 
 * Author: Allen B. Downey
 * Source: https://greenteapress.com/thinkdast/html/thinkdast008.html
 * 
 */

public class WikiNodeIterable implements Iterable<Node> {

    private Node root;

    public WikiNodeIterable(Node root) {
        this.root = root;
    }

    @Override
    public Iterator<Node> iterator() {
        return new WikiNodeIterator(root);
    }

    private class WikiNodeIterator implements Iterator<Node> {

        Deque<Node> stack;

        public WikiNodeIterator(Node node) {
            stack = new ArrayDeque<Node>();
            stack.push(root);
        }

        @Override
        public boolean hasNext() {
            return !stack.isEmpty();
        }

        @Override
        public Node next() {
            if (stack.isEmpty()) {
                throw new NoSuchElementException();
            }

            Node node = stack.pop();
            List<Node> nodes = new ArrayList<Node>(node.childNodes());
            Collections.reverse(nodes);
            for (Node child : nodes) {
                stack.push(child);
            }
            return node;
        }
    }
}
