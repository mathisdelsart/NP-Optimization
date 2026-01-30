import matplotlib.pyplot as plt

# Execution time data (non-normalized)
run_times = {
    8: sorted([20.38, 3.25, 0.58, 0.38, 1.47, 0.85, 0.45, 0.39, 0.56, 0.42]),
    10: sorted([3.57, 2.16, 2.20, 2.05, 2.71, 2.63, 2.19, 13.15, 1.74, 1.68]),
    18: sorted([2839.30, 2377.88, 2394.45, 2412.79, 2508.60, 2263.42, 2140.09, 2539.63, 2546.68, 2608.56])
}

range_10 = list(range(1, 11))
range_30 = list(range(1, 31))
all_run_time = sorted(run_times[8] + run_times[10] + run_times[18])

### Plotting the number of instances solved over normalized time ###

def normalize(data):
    min_val = min(data)
    max_val = max(data)
    return [(x - min_val) / (max_val - min_val) for x in data]

normalized_8 = normalize(run_times[8])
normalized_10 = normalize(run_times[10])
normalized_18 = normalize(run_times[18])
normalized_all = normalize(sorted(run_times[8] + run_times[10] + run_times[18]))

normalized_8.insert(0, 0)
normalized_10.insert(0, 0)
normalized_18.insert(0, 0)
normalized_all.insert(0, 0)

range_10.insert(0, 0)
range_30.insert(0, 0)

plt.figure(figsize=(12, 6))
plt.step(normalized_8, range_10, label='Instance Size 8', where='post', marker='o', color='royalblue', linewidth=2)
plt.step(normalized_10, range_10, label='Instance Size 10', where='post', marker='s', color='coral', linewidth=2)
plt.step(normalized_18, range_10, label='Instance Size 18', where='post', marker='^', color='forestgreen', linewidth=2)
plt.step(normalized_all, range_30, label='All Instances Combined', where='post', marker='d', color='purple', linewidth=2)

plt.title('Number of Instances Solved Over Normalised Time', fontsize=16)
plt.xlabel('Normalised Time', fontsize=14)
plt.ylabel('Number of Instances Solved', fontsize=14)
plt.xlim(0, 1 + 0.01)
plt.ylim(0, 30.5)
plt.legend(fontsize=12)
plt.tight_layout()
plt.grid(color='gray', linestyle='--', linewidth=0.5)
plt.savefig('../../../tex/dynamicprogramming/Figures/tsp_instances_solved_over_normalised_time.pdf')
plt.show()

### Plotting the number of instances solved over time ###

max_value = all_run_time[-1]
offset = 0.5 * max_value
end_value = max_value + offset

run_times[8].append(end_value)
run_times[10].append(end_value)
run_times[18].append(end_value)
all_run_time.append(end_value)
range_10.append(10)
range_30.append(30)

run_times[8].insert(0, 0)
run_times[10].insert(0, 0)
run_times[18].insert(0, 0)
all_run_time.insert(0, 0)

plt.figure(figsize=(12, 6))
plt.step(run_times[8], range_10, label='Instance Size 8', where='post', marker='o', color='royalblue', linewidth=2)
plt.step(run_times[10], range_10, label='Instance Size 10', where='post', marker='s', color='coral', linewidth=2)
plt.step(run_times[18], range_10, label='Instance Size 18', where='post', marker='^', color='forestgreen', linewidth=2)
plt.step(all_run_time, range_30, label='All Instances Combined', where='post', marker='d', color='purple', linewidth=2)

plt.title('Number of Instances Solved Over Time', fontsize=16)
plt.xlabel('Time (ms)', fontsize=14)
plt.ylabel('Number of Instances Solved', fontsize=14)
plt.xlim(all_run_time[1] - 0.05, all_run_time[-1] - 500)
plt.ylim(-0.5, 30.5)
plt.xscale('log')
plt.legend(fontsize=12)
plt.grid(color='gray', linestyle='--', linewidth=0.7)
plt.tight_layout()
plt.savefig('../../../tex/dynamicprogramming/Figures/tsp_instances_solved_over_time.pdf')
plt.show()