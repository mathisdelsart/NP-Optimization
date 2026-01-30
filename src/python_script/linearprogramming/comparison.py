import ast
from matplotlib.lines import Line2D
from matplotlib.patches import Patch
import numpy as np
from matplotlib import pyplot as plt

def generate_cactus_plot(times_ff, times_lp):
    
    all_times = sorted(times_ff + times_lp)
    all_times = [min(all_times) - 0.00005] + all_times + [max(all_times) + 20]

    cum_ff = [np.sum(np.array(times_ff) <= t) for t in all_times]
    cum_lp = [np.sum(np.array(times_lp) <= t) for t in all_times]

    max_time_ff = max(times_ff)
    max_time_lp = max(times_lp)

    min_time_ff = min(times_ff)
    min_time_lp = min(times_lp)

    plt.figure(figsize=(12, 8))
    
    plt.step(all_times, cum_ff, label=f'Ford-Fulkerson\nMin Time: {min_time_ff:.1e}s\nMax Time: {max_time_ff:.2f}s', where='post', color='blue', linewidth=2)
    plt.step(all_times, cum_lp, label=f'LP with FlowMatrices\nMin Time: {min_time_lp:.2f}s\nMax Time: {max_time_lp:.2f}s', where='post', color='orange', linewidth=2)

    plt.xscale('log')
    plt.xlim(left=min(all_times), right=max(all_times))
    plt.xlabel('Time Limit [seconds]', fontsize=14)
    plt.ylabel('Number of Instances Solved', fontsize=14)
    plt.title('Comparative Performance Analysis of Max Flow Algorithms', fontsize=16)
    plt.legend(loc='upper left', fontsize=14)
    plt.grid(True)
    plt.xticks(fontsize=12)
    plt.yticks(fontsize=12)
    plt.tight_layout()
    plt.savefig('../../../tex/linearprogramming/Figures/comparison_algo_cumm.pdf')
    plt.show()


def plot_comparison(times_ff, times_lp):

    plt.figure(figsize=(12, 8))
    
    # Used ChatGPT to generate the contour sections
    x = np.linspace(0, 1000, 2000)
    y = np.linspace(0, 1000, 2000)
    X, Y = np.meshgrid(x, y)
    Z = X - Y
    plt.contourf(X, Y, Z, levels=[-1000, 0], colors='lightcoral', alpha=0.7)
    plt.contourf(X, Y, Z, levels=[0, 1000], colors='lightblue', alpha=0.7)
    legend_elements = [
        Patch(facecolor='lightcoral', edgecolor='lightcoral', label='LP with FlowMatrices is faster'),
        Line2D([0], [0], color='red', linestyle='--', linewidth=2, label='Equal Performance'),
        Patch(facecolor='lightblue', edgecolor='lightblue', label='Ford-Fulkerson is faster'),
        Line2D([0], [0], marker='o', color='w', label='Instances Solved', 
                markerfacecolor='blue', markersize=10, alpha=0.8, markeredgecolor='black')
    ]


    plt.scatter(times_lp, times_ff, color='blue', 
                label='Instances Solved', alpha=0.8, edgecolor='black', s=100)

    lims = [
        min(min(times_lp), min(times_ff)),
        max(max(times_lp), max(times_ff)),
    ]
    plt.plot(lims, lims, 'r--', label='Equal Performance', linewidth=2)

    plt.xlabel('Running Time (LP with FlowMatrices Algorithm) [seconds]', fontsize=14)
    plt.ylabel('Running Time (Ford-Fulkerson Algorithm) [seconds]', fontsize=14)
    plt.title('Comparative Performance Analysis of Max Flow Algorithms', fontsize=16)

    plt.legend(handles=legend_elements, loc='upper right', fontsize=14)
    plt.grid(True, which='both', linestyle='--', linewidth=0.7)

    plt.xlim(left=0.5, right=200)
    plt.ylim(bottom=0.0001, top=10)

    plt.xscale('log')
    plt.yscale('log')

    plt.tight_layout()
    plt.savefig('../../../tex/linearprogramming/Figures/comparison_algo_log_xy.pdf')
    plt.show()



def read_list_from_file(file_path):
    try:
        with open(file_path, 'r') as file:
            file_content = file.read().strip()
            python_list = ast.literal_eval(file_content)
            return python_list
    except (FileNotFoundError, SyntaxError) as e:
        print(f"Error reading the file: {e}")
        return []


times_ff = read_list_from_file("solving_times_FordFulkerson.txt")
times_lp = read_list_from_file("solving_times_FlowMatrices_LP.txt")

generate_cactus_plot(times_ff, times_lp)
plot_comparison(times_ff, times_lp)