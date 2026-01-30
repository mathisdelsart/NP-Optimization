import numpy as np
import matplotlib.pyplot as plt

def read_list_from_file(file_path):
    with open(file_path, 'r') as f:
        content = f.read()
        content = content[1:]
        content = content[:-1]
        data_list = [float(x) for x in content.split(',')]
    return data_list

file_path = 'optimal_gaps_dfs.txt'
dfs_optimality_gap = read_list_from_file(file_path)

file_path = 'optimal_gaps_bfs.txt'
bfs_optimality_gap = read_list_from_file(file_path)

dfs_iterations = np.arange(len(dfs_optimality_gap))
bfs_iterations = np.arange(len(bfs_optimality_gap))

final_iteration_bfs = len(bfs_optimality_gap)
final_iteration_dfs = len(dfs_optimality_gap)


## Log Plot ##

plt.figure(figsize=(12, 7))
line_dfs = plt.step(dfs_iterations, dfs_optimality_gap, label='Depth-First Search (DFS)', where='post', linewidth=2)
line_bfs = plt.step(bfs_iterations, bfs_optimality_gap, label='Best-First Search (BFS)', where='post', linewidth=2)
plt.title('Evolution of Optimality Gap Over Iterations', fontsize=18)
plt.xlabel('# Iterations', fontsize=14)
plt.ylabel('Optimality Gap (%)', fontsize=14)
plt.ylim(0 - 2, 100 + 2)
plt.xlim(1, max(final_iteration_bfs, final_iteration_dfs) * 1.1)
plt.xscale("log")
scatter_dfs = plt.scatter(final_iteration_dfs, 0.0, zorder=5, label="# Iterations: {}".format(final_iteration_dfs))
scatter_bfs = plt.scatter(final_iteration_bfs, 0.0, zorder=5, label="# Iterations: {}".format(final_iteration_bfs))
plt.grid(True, linestyle='--', alpha=0.7)
plt.legend()
plt.tight_layout()
plt.savefig("../../../tex/branchandbound/Figures/OptimalityGap_evolution.pdf")
plt.show()



## Linear Plot ##

plt.figure(figsize=(12, 7))
line_dfs = plt.step(dfs_iterations, dfs_optimality_gap, label='Depth-First Search (DFS)', where='post', linewidth=2)
line_bfs = plt.step(bfs_iterations, bfs_optimality_gap, label='Best-First Search (BFS)', where='post', linewidth=2)
plt.title('Evolution of Optimality Gap Over Iterations', fontsize=18)
plt.xlabel('# Iterations', fontsize=14)
plt.ylabel('Optimality Gap (%)', fontsize=14)
plt.ylim(0 - 2, 100 + 2)
plt.xlim(1, max(final_iteration_bfs, final_iteration_dfs) * 1.02)
scatter_dfs = plt.scatter(final_iteration_dfs, 0.0, zorder=5, label="# Iterations: {}".format(final_iteration_dfs))
scatter_bfs = plt.scatter(final_iteration_bfs, 0.0, zorder=5, label="# Iterations: {}".format(final_iteration_bfs))
plt.grid(True, linestyle='--', alpha=0.7)
plt.legend()
plt.tight_layout()
plt.savefig("../../../tex/branchandbound/Figures/OptimalityGap_evolution_linear.pdf")
plt.show()