import numpy as np
import matplotlib.pyplot as plt

# Parameters
nb_iterations = 100
iterations = range(1, nb_iterations + 1)
mu_1 = 0.1
mu_2 = 0.2

# Random values for now

lower_bound_mu_1 = [
    399.0, 400.4, 402.0, 403.4, 405.0, 406.4, 407.8, 409.0, 410.4, 411.5, 412.5, 413.2, 414.1, 414.8, 415.8, 416.3, 
    417.1, 417.6, 418.0, 418.5, 419.0, 419.4, 419.8, 420.1, 420.5, 420.9, 421.4, 421.7, 422.3, 422.5, 422.8, 423.3, 
    423.6, 424.0, 424.3, 424.6, 425.1, 425.4, 425.6, 425.8, 426.3, 426.6, 426.9, 427.1, 427.6, 427.8, 428.0, 428.2, 
    428.7, 428.9, 429.2, 429.5, 429.7, 429.9, 430.0, 430.4, 430.8, 431.0, 431.2, 431.3, 431.7, 432.0, 432.2, 432.4, 
    432.8, 433.0, 433.3, 433.5, 433.7, 433.9, 434.2, 434.4, 434.7, 434.8, 435.1, 435.4, 435.6, 436.0, 436.1, 436.3, 
    436.5, 436.7, 437.1, 437.2, 437.5, 437.7, 438.0, 438.3, 438.4, 438.6, 438.9, 439.1, 439.2, 439.6, 439.8, 440.1, 
    440.2, 440.6, 440.7, 441.0
]

lower_bound_mu_2 = [
    399.0, 401.8, 405.0, 407.6, 410.4, 412.4, 413.8, 415.8, 416.8, 418.0, 418.6, 419.6, 420.2, 421.0, 422.0, 422.4, 
    423.2, 424.0, 424.8, 425.4, 426.2, 426.6, 427.2, 427.8, 428.4, 428.8, 429.6, 430.0, 430.4, 430.8, 431.6, 431.6, 
    432.4, 432.8, 433.6, 434.0, 434.4, 434.6, 435.4, 436.0, 436.4, 436.8, 437.6, 437.8, 438.2, 438.6, 439.0, 439.8, 
    440.0, 440.4, 440.8, 441.4, 442.0, 442.4, 443.0, 443.2, 443.6, 444.4, 444.6, 445.2, 445.6, 446.0, 446.4, 446.6, 
    446.6, 447.2, 447.4, 447.8, 448.0, 448.4, 448.4, 448.4, 448.6, 449.0, 449.0, 449.0, 449.4, 449.4, 449.4, 449.8, 
    449.8, 449.8, 450.2, 450.2, 450.4, 450.4, 450.4, 450.4, 450.6, 450.8, 450.8, 450.8, 451.2, 451.2, 451.2, 451.6, 
    451.6, 451.6, 451.6, 452.0
]

# Plotting results
plt.figure(figsize=(12, 7))

plt.step(iterations, lower_bound_mu_1, label=fr'$\mu$ = {mu_1}', where='post', linewidth=2)
plt.step(iterations, lower_bound_mu_2, label=fr'$\mu$ = {mu_2}', where='post', linewidth=2)

plt.scatter(nb_iterations, lower_bound_mu_1[-1], zorder=5, label="Final Lower Bound: {}".format(lower_bound_mu_1[-1]))
plt.scatter(nb_iterations, lower_bound_mu_2[-1], zorder=5, label="Final Lower Bound: {}".format(lower_bound_mu_2[-1]))


plt.title('Evolution of the Held-Karp Lower Bound Over Iterations', fontsize=18)
plt.xlabel('# Iterations', fontsize=14)
plt.ylabel('Held-Karp Lower Bound', fontsize=14)
plt.ylim(398)
plt.xlim(0, 100 + 1)

plt.grid(True, linestyle='--', alpha=0.7)

plt.legend(
    title=r'Update Rule: $\pi_i$ $\leftarrow$ $\pi_i$ + $\mu$ * (2 - deg(i)), $\forall_i$',
    fontsize=12, title_fontsize=12, shadow=True, fancybox=True)

plt.tight_layout()
plt.savefig("../../../tex/branchandbound/Figures/HeldKartLB_evolution.pdf")
plt.show()