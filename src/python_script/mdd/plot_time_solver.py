import matplotlib.pyplot as plt
import numpy as np

def get_list_from_file(file_name):
    with open(file_name, "r") as file:
        lines = file.readlines()
        return [float(line.strip()) for line in lines]

def get_times():
    return {
        "1": get_list_from_file("mdd_time_solver_1.txt"),
        "50": get_list_from_file("mdd_time_solver_50.txt"),
        "100": get_list_from_file("mdd_time_solver_100.txt"),
        "1000": get_list_from_file("mdd_time_solver_1000.txt"),
        "2000": get_list_from_file("mdd_time_solver_2000.txt"),
        "5000": get_list_from_file("mdd_time_solver_5000.txt"),
        "10000": get_list_from_file("mdd_time_solver_10000.txt"),
    }

def cactus_plot_MDD_cumulative(running_times):
    plt.figure(figsize=(10, 6))

    for width, times in running_times.items():
        cumsum_times = np.cumsum(np.array(times) / 1000000000).tolist()
        y_values = np.arange(0, len(cumsum_times) + 1).tolist()
        plt.step([0] + cumsum_times, y_values, where="post", label=width, linewidth=2, alpha=0.7, marker="o", markersize=5)

    plt.xscale("log")

    plt.xticks(fontsize=14)
    plt.yticks(range(0, 21, 2), fontsize=12)

    plt.xlabel("Maximum Time Allowed [seconds]", fontsize=15)
    plt.ylabel("Cumulative Number of Problems Solved [/]", fontsize=15)
    plt.title("Experimental Comparison of Widths for the\nMDD Solver Based on Solving Times", fontsize=20, fontweight="bold")
    plt.legend(title="Widths", fontsize=16, title_fontsize=16, loc="upper left")
    plt.grid(True, which="both", linestyle="--", linewidth=0.5, alpha=0.7)
    plt.tight_layout()
    plt.savefig("../../../tex/mdd/Figures/mdd_cum_time_solver.pdf", format="pdf")
    plt.show()

running_times = get_times()
cactus_plot_MDD_cumulative(running_times)