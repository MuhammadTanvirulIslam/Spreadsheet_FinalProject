import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public final class DependencyGraph {
    private final Map<CellAddress, Set<CellAddress>> dependencies = new HashMap<>();
    private final Map<CellAddress, Set<CellAddress>> dependents = new HashMap<>();

    public void addOrUpdate(CellAddress address, Set<CellAddress> newReferences) {
        for (CellAddress referenced : newReferences) {
            if (address.equals(referenced) || reaches(referenced, address)) {
                throw new SpreadsheetException("Circular reference: " + address
                        + " cannot depend on " + referenced + ".");
            }
        }
        for (CellAddress old : dependencies.getOrDefault(address, Collections.emptySet())) {
            Set<CellAddress> incoming = dependents.get(old);
            if (incoming != null) {
                incoming.remove(address);
                if (incoming.isEmpty()) dependents.remove(old);
            }
        }
        if (newReferences.isEmpty()) dependencies.remove(address);
        else dependencies.put(address, new HashSet<>(newReferences));
        for (CellAddress referenced : newReferences) {
            dependents.computeIfAbsent(referenced, ignored -> new HashSet<>()).add(address);
        }
    }

    private boolean reaches(CellAddress start, CellAddress target) {
        Deque<CellAddress> todo = new ArrayDeque<>();
        Set<CellAddress> seen = new HashSet<>();
        todo.push(start);
        while (!todo.isEmpty()) {
            CellAddress current = todo.pop();
            if (current.equals(target)) return true;
            if (!seen.add(current)) continue;
            for (CellAddress next : dependencies.getOrDefault(current, Collections.emptySet())) {
                todo.push(next);
            }
        }
        return false;
    }

    public Set<CellAddress> getAffectedCells(CellAddress changed) {
        Set<CellAddress> affected = new TreeSet<>();
        Deque<CellAddress> queue = new ArrayDeque<>();
        queue.add(changed);
        while (!queue.isEmpty()) {
            CellAddress current = queue.removeFirst();
            if (!affected.add(current)) continue;
            queue.addAll(dependents.getOrDefault(current, Collections.emptySet()));
        }
        return affected;
    }

    public Set<CellAddress> getDependencies(CellAddress address) {
        return Collections.unmodifiableSet(dependencies.getOrDefault(address, Collections.emptySet()));
    }
}
