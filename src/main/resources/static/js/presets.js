(() => {
    const presets = {
        student: [43.3, 120, 17, 1],
        homemaker: [129.9, 250, 30, 1],
        professional: [346.4, 350, 30, 5],
        business: [649.5, 400, 43, 25],
        remote: [86.6, 300, 26, 2],
        industrial: [433, 450, 43, 3],
        government: [866, 500, 43, 40],
        retired: [64.95, 200, 22, 0],
        medical: [259.8, 300, 35, 2],
        tech: [303.1, 350, 26, 5],
        airline: [129.9, 250, 35, 100],
        activist: [21.65, 150, 0, 0]
    };

    const selector = document.querySelector("#preset");
    if (!selector) return;

    selector.addEventListener("change", () => {
        const values = presets[selector.value];
        if (!values) return;
        ["#carKmMonth", "#electricityKwhMonth", "#meatMealsMonth", "#flightsPerYear"]
            .forEach((target, index) => {
                document.querySelector(target).value = values[index];
            });
    });
})();
