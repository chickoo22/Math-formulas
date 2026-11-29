package com.example.data.repository

data class PhysicalConstant(
    val name: String,
    val symbol: String,
    val value: String,
    val unit: String,
    val category: String,
    val description: String
)

object ConstantsDataProvider {

    val CONSTANTS: List<PhysicalConstant> = listOf(
        PhysicalConstant(
            name = "Speed of Light in Vacuum",
            symbol = "c",
            value = "3.00 × 10⁸",
            unit = "m/s",
            category = "Universal Constants",
            description = "Absolute speed limit of the universe in vacuum. Used in relativity, optics, and mass-energy conversions."
        ),
        PhysicalConstant(
            name = "Planck's Constant",
            symbol = "h",
            value = "6.626 × 10⁻³⁴",
            unit = "J·s  (or eV·s)",
            category = "Quantum Physics",
            description = "Fundamental quantum of action relating photon energy to frequency (E = hν). Also h ≈ 4.14 × 10⁻¹⁵ eV·s."
        ),
        PhysicalConstant(
            name = "Elementary Charge",
            symbol = "e",
            value = "1.602 × 10⁻¹⁹",
            unit = "C",
            category = "Electromagnetism",
            description = "Magnitude of electric charge carried by a single proton or electron."
        ),
        PhysicalConstant(
            name = "Avogadro's Number",
            symbol = "N_A",
            value = "6.022 × 10²³",
            unit = "mol⁻¹",
            category = "Physical Chemistry",
            description = "Number of constituent particles (molecules, atoms, or ions) in one mole of a substance."
        ),
        PhysicalConstant(
            name = "Universal Gas Constant",
            symbol = "R",
            value = "8.314",
            unit = "J/(mol·K)  [0.0821 L·atm/(mol·K)]",
            category = "Thermodynamics",
            description = "Relates energy scale to temperature scale in the ideal gas law PV = nRT."
        ),
        PhysicalConstant(
            name = "Permittivity of Free Space",
            symbol = "ε₀",
            value = "8.854 × 10⁻¹²",
            unit = "C²/(N·m²)  [F/m]",
            category = "Electrostatics",
            description = "Measures ability of vacuum to permit electric field lines. 1/(4πε₀) ≈ 9 × 10⁹."
        ),
        PhysicalConstant(
            name = "Permeability of Free Space",
            symbol = "μ₀",
            value = "4π × 10⁻⁷  (≈ 1.257 × 10⁻⁶)",
            unit = "T·m/A  [H/m]",
            category = "Magnetism",
            description = "Measures magnetic field response in vacuum. Relates to speed of light via c = 1/√(μ₀ε₀)."
        ),
        PhysicalConstant(
            name = "Gravitational Constant",
            symbol = "G",
            value = "6.674 × 10⁻¹¹",
            unit = "N·m²/kg²",
            category = "Mechanics",
            description = "Proportionality constant in Newton's law of universal gravitation (F = G m₁m₂ / r²)."
        ),
        PhysicalConstant(
            name = "Boltzmann Constant",
            symbol = "k_B",
            value = "1.381 × 10⁻²³",
            unit = "J/K",
            category = "Thermodynamics",
            description = "Relates average kinetic energy of gas particles to thermodynamic temperature (E = ³/₂ k_B T)."
        ),
        PhysicalConstant(
            name = "Mass of Electron",
            symbol = "m_e",
            value = "9.109 × 10⁻³¹",
            unit = "kg  (0.511 MeV/c²)",
            category = "Atomic Physics",
            description = "Rest mass of a subatomic electron."
        ),
        PhysicalConstant(
            name = "Mass of Proton",
            symbol = "m_p",
            value = "1.673 × 10⁻²⁷",
            unit = "kg  (938.3 MeV/c²)",
            category = "Atomic Physics",
            description = "Rest mass of a subatomic proton (approx 1836 times heavier than electron)."
        ),
        PhysicalConstant(
            name = "Faraday Constant",
            symbol = "F",
            value = "96,485",
            unit = "C/mol",
            category = "Electrochemistry",
            description = "Total electric charge carried by one mole of electrons (F = e · N_A)."
        ),
        PhysicalConstant(
            name = "Stefan-Boltzmann Constant",
            symbol = "σ",
            value = "5.670 × 10⁻⁸",
            unit = "W/(m²·K⁴)",
            category = "Thermodynamics",
            description = "Relates total radiant power emitted by a black body to its temperature (P = σAT⁴)."
        ),
        PhysicalConstant(
            name = "Wien's Displacement Constant",
            symbol = "b",
            value = "2.898 × 10⁻³",
            unit = "m·K",
            category = "Thermodynamics",
            description = "Peak wavelength of black-body radiation is inversely proportional to temperature (λ_max = b / T)."
        ),
        PhysicalConstant(
            name = "Rydberg Constant",
            symbol = "R_∞",
            value = "1.097 × 10⁷",
            unit = "m⁻¹",
            category = "Atomic Physics",
            description = "Relates to wavelengths of spectral lines of hydrogen and hydrogen-like atoms."
        ),
        PhysicalConstant(
            name = "Coulomb's Constant",
            symbol = "k_e",
            value = "8.988 × 10⁹",
            unit = "N·m²/C²",
            category = "Electrostatics",
            description = "Proportionality constant in Coulomb's law (F = k_e q₁q₂ / r²). Equal to 1/(4πε₀)."
        ),
        PhysicalConstant(
            name = "Mass of Neutron",
            symbol = "m_n",
            value = "1.675 × 10⁻²⁷",
            unit = "kg  (939.6 MeV/c²)",
            category = "Atomic Physics",
            description = "Rest mass of a neutron, slightly heavier than a proton."
        ),
        PhysicalConstant(
            name = "Atomic Mass Unit",
            symbol = "u",
            value = "1.661 × 10⁻²⁷",
            unit = "kg  (931.5 MeV/c²)",
            category = "Atomic Physics",
            description = "Defined as 1/12 the mass of a carbon-12 atom. Standard unit for expressing atomic masses."
        ),
        PhysicalConstant(
            name = "Hubble Constant",
            symbol = "H₀",
            value = "≈ 70",
            unit = "km/(s·Mpc)",
            category = "Cosmology",
            description = "Rate of expansion of the universe. Relates recession velocity to distance (v = H₀d)."
        ),
        PhysicalConstant(
            name = "Reduced Planck Constant",
            symbol = "ℏ",
            value = "1.055 × 10⁻³⁴",
            unit = "J·s",
            category = "Quantum Physics",
            description = "h-bar = h / 2π. Appears in Heisenberg uncertainty principle and Schrödinger equation."
        ),
        PhysicalConstant(
            name = "Bohr Radius",
            symbol = "a₀",
            value = "5.292 × 10⁻¹¹",
            unit = "m",
            category = "Atomic Physics",
            description = "Most probable distance between nucleus and electron in a ground-state hydrogen atom."
        ),
        PhysicalConstant(
            name = "Fine-Structure Constant",
            symbol = "α",
            value = "≈ 1/137  (7.297 × 10⁻³)",
            unit = "dimensionless",
            category = "Quantum Physics",
            description = "Characterizes the strength of the electromagnetic interaction between elementary charged particles."
        ),
        PhysicalConstant(
            name = "Standard Acceleration of Gravity",
            symbol = "g",
            value = "9.807",
            unit = "m/s²",
            category = "Mechanics",
            description = "Nominal gravitational acceleration at Earth's surface used as a standard reference value."
        ),
        PhysicalConstant(
            name = "Standard Atmosphere",
            symbol = "atm",
            value = "101,325",
            unit = "Pa",
            category = "Thermodynamics",
            description = "Standard reference atmospheric pressure at sea level (1 atm = 101.325 kPa = 760 mmHg)."
        ),
        PhysicalConstant(
            name = "Electron Volt",
            symbol = "eV",
            value = "1.602 × 10⁻¹⁹",
            unit = "J",
            category = "Atomic Physics",
            description = "Energy gained by one electron accelerated through a potential difference of one volt."
        ),
        PhysicalConstant(
            name = "Magnetic Flux Quantum",
            symbol = "Φ₀",
            value = "2.068 × 10⁻¹⁵",
            unit = "Wb",
            category = "Quantum Physics",
            description = "Quantum of magnetic flux passing through a superconducting loop (Φ₀ = h / 2e)."
        ),
        PhysicalConstant(
            name = "Bohr Magneton",
            symbol = "μ_B",
            value = "9.274 × 10⁻²⁴",
            unit = "J/T",
            category = "Atomic Physics",
            description = "Natural unit for expressing magnetic moment of an electron due to its orbital or spin angular momentum."
        ),
        PhysicalConstant(
            name = "Specific Heat of Water",
            symbol = "c_w",
            value = "4,186",
            unit = "J/(kg·K)",
            category = "Thermodynamics",
            description = "Energy required to raise the temperature of 1 kg of water by 1 K at standard conditions."
        ),
        PhysicalConstant(
            name = "Molar Mass of Air",
            symbol = "M_air",
            value = "≈ 28.97",
            unit = "g/mol",
            category = "Physical Chemistry",
            description = "Average molar mass of dry air (≈ 78% N₂ + 21% O₂ + 1% Ar)."
        ),
        PhysicalConstant(
            name = "Speed of Sound in Air",
            symbol = "v_s",
            value = "≈ 343",
            unit = "m/s  (at 20 °C)",
            category = "Mechanics",
            description = "Speed at which sound waves propagate through dry air at room temperature and standard pressure."
        )
    )
}
