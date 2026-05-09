package com.duoc.backend;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
@Order(2)
public class DataLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final PetRepository         petRepository;
    private final PatientRepository     patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final InvoiceRepository     invoiceRepository;
    private final UserRepository        userRepository;
    private final PasswordEncoder       passwordEncoder;

    public DataLoader(PetRepository petRepository,
                      PatientRepository patientRepository,
                      AppointmentRepository appointmentRepository,
                      InvoiceRepository invoiceRepository,
                      UserRepository userRepository,
                      PasswordEncoder passwordEncoder) {
        this.petRepository         = petRepository;
        this.patientRepository     = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.invoiceRepository     = invoiceRepository;
        this.userRepository        = userRepository;
        this.passwordEncoder       = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (petRepository.count() > 0) {
            log.info("DataLoader: base de datos ya contiene datos, omitiendo carga.");
            return;
        }
        log.info("DataLoader: cargando datos de demo...");

        // ── Usuarios ──────────────────────────────────────────
        createUser("admin",       "admin@unidosanimales.cl",       "admin123");
        createUser("coordinador", "coordinador@unidosanimales.cl", "coord123");
        createUser("voluntario",  "voluntario@unidosanimales.cl",  "vol123");

        // ── Mascotas ──────────────────────────────────────────
        pet("Luna",   "Perro", "Labrador Dorado",  2, "Hembra", "Santiago Centro", "available");
        pet("Simba",  "Gato",  "Siamés",           3, "Macho",  "Providencia",     "available");
        pet("Rocky",  "Perro", "Mestizo",          4, "Macho",  "Maipú",           "available");
        pet("Mía",    "Gato",  "Angora",           1, "Hembra", "Las Condes",      "available");
        pet("Thor",   "Perro", "Golden Retriever", 5, "Macho",  "Ñuñoa",           "available");
        pet("Nala",   "Perro", "Mestiza",          2, "Hembra", "La Florida",      "adopted");
        pet("Pelusa", "Gato",  "Persa",            6, "Hembra", "Vitacura",        "available");
        pet("Max",    "Perro", "Beagle",           3, "Macho",  "Pudahuel",        "available");

        // ── Pacientes ─────────────────────────────────────────
        Patient pLuna  = patient("Luna",  "Perro", "Labrador Dorado", 2, "María González");
        Patient pSimba = patient("Simba", "Gato",  "Siamés",          3, "Carlos Pérez");
        Patient pRocky = patient("Rocky", "Perro", "Mestizo",         4, "Ana Martínez");
        Patient pMax   = patient("Max",   "Perro", "Beagle",          3, "Pedro Soto");

        // ── Citas ─────────────────────────────────────────────
        Appointment a1 = appointment(pLuna.getId(),  LocalDate.of(2026,5,10), LocalTime.of(10,0),  "Control de rutina",        "Dr. Rodrigo Soto");
        Appointment a2 = appointment(pSimba.getId(), LocalDate.of(2026,5,11), LocalTime.of(11,30), "Vacunación anual",         "Dra. Valentina Ríos");
        Appointment a3 = appointment(pRocky.getId(), LocalDate.of(2026,5,12), LocalTime.of(9,0),   "Revisión post operatoria", "Dr. Rodrigo Soto");
        appointment(pMax.getId(),   LocalDate.of(2026,5,15), LocalTime.of(14,0),  "Primera consulta",         "Dra. Valentina Ríos");

        // ── Facturas (con items vinculados correctamente) ─────
        createInvoice(a1.getId(), LocalDate.of(2026,5,10), new BigDecimal("0.19"),
                "Control rutina + vacuna",
                List.of(
                    new Object[]{InvoiceLineItemType.SERVICE,    "Consulta veterinaria", 1, new BigDecimal("15000")},
                    new Object[]{InvoiceLineItemType.MEDICATION, "Vacuna antirrábica",   1, new BigDecimal("10000")}
                ));

        createInvoice(a2.getId(), LocalDate.of(2026,5,11), new BigDecimal("0.19"),
                "Vacunación anual felino",
                List.of(
                    new Object[]{InvoiceLineItemType.SERVICE,    "Consulta veterinaria", 1, new BigDecimal("8000")},
                    new Object[]{InvoiceLineItemType.MEDICATION, "Vacuna triple felina", 1, new BigDecimal("10000")}
                ));

        createInvoice(a3.getId(), LocalDate.of(2026,5,12), new BigDecimal("0.19"),
                "Revisión post operatoria",
                List.of(
                    new Object[]{InvoiceLineItemType.SERVICE,          "Consulta especialista",   1, new BigDecimal("20000")},
                    new Object[]{InvoiceLineItemType.MEDICATION,       "Antibiótico 10 días",     1, new BigDecimal("12000")},
                    new Object[]{InvoiceLineItemType.ADDITIONAL_CHARGE,"Materiales de curación",  1, new BigDecimal("3000")}
                ));

        log.info("DataLoader: datos cargados — Mascotas:{} Pacientes:{} Citas:{} Facturas:{} Usuarios:{}",
                petRepository.count(), patientRepository.count(),
                appointmentRepository.count(), invoiceRepository.count(),
                userRepository.count());
        log.info("Credenciales: admin/admin123 | coordinador/coord123 | voluntario/vol123");
    }

    // ── Helpers ───────────────────────────────────────────────

    private void createUser(String username, String email, String rawPassword) {
        if (!userRepository.existsByUsername(username)) {
            User u = new User();
            u.setUsername(username);
            u.setEmail(email);
            u.setPassword(passwordEncoder.encode(rawPassword));
            userRepository.save(u);
        }
    }

    private void pet(String name, String species, String breed, int age,
                     String gender, String location, String status) {
        Pet p = new Pet();
        p.setName(name); p.setSpecies(species); p.setBreed(breed);
        p.setAge(age);   p.setGender(gender);   p.setLocation(location);
        p.setStatus(status); p.setPhotos(List.of());
        petRepository.save(p);
    }

    private Patient patient(String name, String species, String breed, int age, String owner) {
        Patient p = new Patient();
        p.setName(name); p.setSpecies(species); p.setBreed(breed);
        p.setAge(age);   p.setOwner(owner);
        return patientRepository.save(p);
    }

    private Appointment appointment(Integer patientId, LocalDate date, LocalTime time,
                                    String reason, String vet) {
        Appointment a = new Appointment();
        a.setPatientId(patientId); a.setDate(date); a.setTime(time);
        a.setReason(reason);       a.setVeterinarian(vet);
        return appointmentRepository.save(a);
    }

    private void createInvoice(Integer appointmentId, LocalDate issueDate,
                               BigDecimal vatRate, String notes,
                               List<Object[]> itemDefs) {
        // 1. Crear y guardar la factura primero (sin ítems)
        Invoice inv = new Invoice();
        inv.setAppointmentId(appointmentId);
        inv.setIssueDate(issueDate);
        inv.setVatRate(vatRate);
        inv.setNotes(notes);
        inv = invoiceRepository.save(inv);

        // 2. Crear ítems con referencia a la factura ya persistida
        for (Object[] def : itemDefs) {
            InvoiceLineItem item = new InvoiceLineItem();
            item.setInvoice(inv);  // ← clave: vincular la factura
            item.setType((InvoiceLineItemType) def[0]);
            item.setDescription((String) def[1]);
            item.setQuantity((Integer) def[2]);
            item.setUnitPrice((BigDecimal) def[3]);
            item.recalculateLineTotal();
            inv.getItems().add(item);
        }

        // 3. Guardar de nuevo con los ítems y calcular totales
        inv.calculateTotals();
        invoiceRepository.save(inv);
    }
}