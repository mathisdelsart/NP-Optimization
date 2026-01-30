import matplotlib.pyplot as plt
import numpy as np

def read_numbers_from_file(file_path):
    with open(file_path, 'r') as file:
        line = file.readline().strip() 
        numbers = [int(x) for x in line.split(',')]
    return numbers

def cumulative_plot_solution_progress(file_no_symmetry, file_with_symmetry):

    cumulative_time_no_symmetry = np.array(read_numbers_from_file(file_no_symmetry)) / 1000000000
    cumulative_time_with_symmetry = np.array(read_numbers_from_file(file_with_symmetry)) / 1000000000

    solutions_no_symmetry = list(range(1, len(cumulative_time_no_symmetry) + 1))
    solutions_with_symmetry = list(range(1, len(cumulative_time_with_symmetry) + 1))
    
    plt.figure(figsize=(12, 8))
    
    plt.step(cumulative_time_no_symmetry, solutions_no_symmetry, label=fr'With Symmetry Breaking\n$\Rightarrow${len(cumulative_time_no_symmetry)} Solutions Found', color='blue', linestyle='-', marker='o', markersize=1, where='post', alpha=0.8)
    plt.step(cumulative_time_with_symmetry, solutions_with_symmetry, label=fr'Without Symmetry Breaking\n$\Rightarrow${len(cumulative_time_with_symmetry)} Solutions Found', color='red', linestyle='-', marker='s', markersize=1, where='post', alpha=0.8)

    plt.tick_params(axis='both', labelsize=14)

    plt.xlabel('Time [seconds]', fontsize=18)
    plt.ylabel('Number of Solutions Found [/]', fontsize=18)
    plt.title(r'Comparison of Number of Solutions Found Over Time\nWith and Without Symmetry Breaking', fontsize=18, fontweight='bold', pad=20)
    
    plt.xlim(min(min(cumulative_time_no_symmetry), min(cumulative_time_with_symmetry)), 1.02 * max(max(cumulative_time_no_symmetry), max(cumulative_time_with_symmetry)))
    plt.ylim(-50, max(max(solutions_no_symmetry), 1.02 * max(solutions_with_symmetry)))

    plt.legend(fontsize=18)
    
    plt.grid(True, which="both", ls="--")
    plt.tight_layout()
    plt.savefig("../../../tex/constraintprogramming/Figures/plot_cumulative_times_broken_symmetries_compar.pdf", format="pdf")
    plt.show()

file_no_symmetry = 'timesMagicSquare_4x4_withSymmetriesBroken.txt'
file_with_symmetry = 'timesMagicSquare_4x4_withoutSymmetriesBroken.txt'

cumulative_plot_solution_progress(file_no_symmetry, file_with_symmetry)