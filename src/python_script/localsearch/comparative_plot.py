import matplotlib.pyplot as plt
import numpy as np

iterations = list(range(0, 201))

def read_list_from_file(filename):
    with open("Datas/" + filename, 'r') as file:
        data = file.read().strip()[1:-1]
        return list(map(float, data.split(', ')))

def process_multiple_runs(filenames):
    means = []
    std_devs = []
    
    for filename in filenames:
        run_data = []
        for run in range(1, 21):
            run_filename = f"{filename}.txt_{run}"
            run_data.append(read_list_from_file(run_filename))
        run_data_array = np.array(run_data)
        means.append(np.mean(run_data_array, axis=0))
        std_devs.append(np.std(run_data_array, axis=0))
    
    return means, std_devs


def plot_compar_methods_BaseLineAndTabu():

    filenames = [
        "RandomInit_BestSelection_Results",
        "RandomInit_Tabu3Selection_Results",
        "RandomInit_Tabu15Selection_Results"
    ]

    means, std_devs = process_multiple_runs(filenames)
    iterations = np.arange(1, 202)

    for i, _ in enumerate(filenames):
        
        title = None
        if i == 0:
            title = "Random Initialization & Best Selection"
        elif i == 1:
            title = "Random Initialization & Tabu Selection (Tabu length = 3)"
        else:
            title = "Random Initialization & Tabu Selection (Tabu length = 15)"

        plt.plot(
            iterations, 
            means[i], 
            label=f"Mean - {title}", 
        )
        plt.fill_between(
            iterations, 
            means[i] - std_devs[i], 
            means[i] + std_devs[i], 
            alpha=0.1
        )

    plt.xlabel('Number Of Iterations [/]')
    plt.ylabel('Objective Function Value [/]')
    plt.xlim(1, 200)
    plt.title('Comparison of Different Initialization Methods and Selection Strategies\nOver 200 Iterations (Mean and Standard Deviation over 20 runs)', fontsize=14, fontweight="bold")
    plt.legend(loc='upper right', fontsize=12)
    plt.grid(True, which="both", linestyle="--", linewidth=0.5)
    plt.tight_layout()
    plt.show()

def plot_compar_all_methods():

    filenames = [
        "RandomInit_BestSelection_Results",
        "PilotInit_Tabu3Selection_Results",
        "PilotInit_Tabu7Selection_Results",
        "PilotInit_Tabu15Selection_Results",
        "PilotInit_Tabu25Selection_Results",
        "PilotInit_KOpt3Selection_Results",
        "PilotInit_KOpt6Selection_Results",
        "PilotInit_KOpt10Selection_Results",
        "PilotInit_KOpt20Selection_Results",
        "BeamSearchInit_5_Tabu3Selection_Results",
        "BeamSearchInit_5_Tabu7Selection_Results",
        "BeamSearchInit_5_Tabu15Selection_Results",
        "BeamSearchInit_5_Tabu25Selection_Results",
        "BeamSearchInit_5_KOpt3Selection_Results",
        "BeamSearchInit_5_KOpt6Selection_Results",
        "BeamSearchInit_5_KOpt10Selection_Results",
        "BeamSearchInit_5_KOpt20Selection_Results",
        "BeamSearchInit_15_Tabu3Selection_Results",
        "BeamSearchInit_15_Tabu7Selection_Results",
        "BeamSearchInit_15_Tabu15Selection_Results",
        "BeamSearchInit_15_Tabu25Selection_Results",
        "BeamSearchInit_15_KOpt3Selection_Results",
        "BeamSearchInit_15_KOpt6Selection_Results",
        "BeamSearchInit_15_KOpt10Selection_Results",
        "BeamSearchInit_15_KOpt20Selection_Results"
    ]

    styles = {
        "RandomInit": {"marker": "o", "linestyle": "none"},
        "PilotInit": {"marker": "s", "linestyle": "--"},
        "BeamSearchInit_5": {"marker": "^", "linestyle": "-."},
        "BeamSearchInit_15": {"marker": "d", "linestyle": ":"},
    }

    means, std_devs = process_multiple_runs(filenames)
    iterations = np.arange(1, 202)

    for i, filename in enumerate(filenames):
        init_type = None
        for key in styles.keys():
            if key in filename:
                init_type = key
                break

        style = styles.get(init_type, {"marker": ".", "linestyle": "-"})

        plt.plot(
            iterations, 
            means[i], 
            label=f"Mean - {filename}", 
            linestyle=style["linestyle"], 
            marker=style["marker"],
            markersize=4
        )
        plt.fill_between(
            iterations, 
            means[i] - std_devs[i], 
            means[i] + std_devs[i], 
            alpha=0.1
        )

    plt.xlabel('Number Of Iterations [/]')
    plt.ylabel('Objective Function Value [/]')
    plt.xscale('log')
    plt.title('Comparison of Different Initialization Methods and Selection Strategies\nOver 200 Iterations (Mean and Standard Deviation over 20 runs)', fontsize=14, fontweight="bold")
    plt.legend(loc='upper right', fontsize=8, ncol=2)
    plt.grid(True, which="both", linestyle="--", linewidth=0.5)
    plt.show()

def compar_best_method():
    filenames = [
        "RandomInit_BestSelection_Results",
        "BeamSearchInit_5_Tabu7Selection_Results"
    ]

    means, std_devs = process_multiple_runs(filenames)
    iterations = np.arange(1, 202)

    for i, filename in enumerate(filenames):
    
        if filename == "RandomInit_BestSelection_Results":
            plt.plot(
                iterations, 
                means[i], 
                label=f"Mean - Random Initialization & Best Selection",
            )
        else:
            plt.plot(
                iterations, 
                means[i], 
                label=f"Mean - Beam Search Initialization (beamWidth = 5)\n            & Tabu Selection (Tabu length = 7)",
            )

        plt.fill_between(
            iterations, 
            means[i] - std_devs[i], 
            means[i] + std_devs[i], 
            alpha=0.3
        )

    plt.xlabel('Number Of Iterations [/]')
    plt.ylabel('Objective Function Value [/]')
    plt.xlim(1, 200)
    plt.title('Comparison of Initialization Methods and Selection Strategies\nWith a Baseline: Mean and Standard Deviation over 20 Runs Across 200 Iterations', fontsize=16, fontweight="bold")
    plt.legend(loc='upper right', fontsize=14)
    plt.grid(True, which="both", linestyle="--", linewidth=0.5)
    plt.tight_layout()
    # plt.savefig("../../../tex/localsearch/Figures/comparative_objFunctionValueBest.pdf", format="pdf")
    plt.show()

plot_compar_methods_BaseLineAndTabu()
plot_compar_all_methods()
compar_best_method()