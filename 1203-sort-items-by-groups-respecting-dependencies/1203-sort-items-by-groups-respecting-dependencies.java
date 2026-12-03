import java.util.*;

class Solution {
    public int[] sortItems(int n, int m, int[] group, List<List<Integer>> beforeItems) {
        // 1. Assign unique group IDs to ungrouped items (-1)
        int totalGroups = m;
        for (int i = 0; i < n; i++) {
            if (group[i] == -1) {
                group[i] = totalGroups++;
            }
        }

        // 2. Initialize graphs and in-degree arrays for both items and groups
        List<List<Integer>> itemGraph = new ArrayList<>();
        int[] itemIndegree = new int[n];
        for (int i = 0; i < n; i++) {
            itemGraph.add(new ArrayList<>());
        }

        List<List<Integer>> groupGraph = new ArrayList<>();
        int[] groupIndegree = new int[totalGroups];
        for (int i = 0; i < totalGroups; i++) {
            groupGraph.add(new ArrayList<>());
        }

        // 3. Populate both graphs based on beforeItems
        for (int curr = 0; curr < n; curr++) {
            for (int prev : beforeItems.get(curr)) {
                itemGraph.get(prev).add(curr);
                itemIndegree[curr]++;

                // Add group dependency only if items belong to different groups
                if (group[prev] != group[curr]) {
                    groupGraph.get(group[prev]).add(group[curr]);
                    groupIndegree[group[curr]]++;
                }
            }
        }

        // 4. Perform Topological Sort on both levels
        List<Integer> sortedItems = topologicalSort(itemGraph, itemIndegree, n);
        List<Integer> sortedGroups = topologicalSort(groupGraph, groupIndegree, totalGroups);

        // If either graph has a cycle, no valid ordering exists
        if (sortedItems.isEmpty() || sortedGroups.isEmpty()) {
            return new int[0];
        }

        // 5. Bucket sorted items by their group (preserves relative item order)
        Map<Integer, List<Integer>> orderedGroups = new HashMap<>();
        for (int item : sortedItems) {
            orderedGroups.computeIfAbsent(group[item], k -> new ArrayList<>()).add(item);
        }

        // 6. Flatten into final result following the sorted group order
        int[] result = new int[n];
        int idx = 0;
        for (int grp : sortedGroups) {
            List<Integer> itemsInGroup = orderedGroups.get(grp);
            if (itemsInGroup != null) {
                for (int item : itemsInGroup) {
                    result[idx++] = item;
                }
            }
        }

        return result;
    }

    private List<Integer> topologicalSort(List<List<Integer>> graph, int[] indegree, int count) {
        List<Integer> order = new ArrayList<>();
        Queue<Integer> queue = new ArrayDeque<>();

        for (int i = 0; i < count; i++) {
            if (indegree[i] == 0) {
                queue.offer(i);
            }
        }

        while (!queue.isEmpty()) {
            int curr = queue.poll();
            order.add(curr);

            for (int next : graph.get(curr)) {
                indegree[next]--;
                if (indegree[next] == 0) {
                    queue.offer(next);
                }
            }
        }

        return order.size() == count ? order : new ArrayList<>();
    }
}