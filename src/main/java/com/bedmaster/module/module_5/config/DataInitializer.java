package com.bedmaster.module.module_5.config;

/**
 * DataInitializer
 *
 * Seeds the database with default routing rules and cohort groups
 * on application startup — runs ONCE only if the tables are empty.
 *
 * Uses CommandLineRunner which Spring Boot auto-executes after the
 * application context is fully loaded.
 *
 * What gets seeded:
 *   - 17 RoutingRules (Device × 4, Isolation × 4, Specialty × 5, Age × 2, LAMA × 1, Gender × 1)
 *   - 17 CohortGroups (one per rule, linked by ruleId)
 */

import com.bedmaster.module.module_5.constants.RuleType;
import com.bedmaster.module.module_5.entities.CohortGroup;
import com.bedmaster.module.module_5.entities.RoutingRule;
import com.bedmaster.module.module_5.repository.CohortGroupRepository;
import com.bedmaster.module.module_5.repository.RoutingRuleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    /**
     * CommandLineRunner runs automatically after Spring Boot starts.
     * The "count() == 0" check prevents duplicate seeding on restarts.
     */
    @Bean
    CommandLineRunner initDatabase(RoutingRuleRepository ruleRepo, CohortGroupRepository cohortRepo) {
        return args -> {

            // Only seed if routing_rule table is empty
            if (ruleRepo.count() == 0) {

                // Device Rules (priority 11 — highest, checked first)
                // expressionJson format: {"flag": "<DeviceFlag>", "required": "<bedAttribute>"}
                saveRule(ruleRepo, RuleType.DEVICE, "{\"flag\": \"Bariatric\",   \"required\": \"bariatricbed\"}", 11);
                saveRule(ruleRepo, RuleType.DEVICE, "{\"flag\": \"Telemetry\",   \"required\": \"telemetrybed\"}", 11);
                saveRule(ruleRepo, RuleType.DEVICE, "{\"flag\": \"Crib\",        \"required\": \"pediatriccrib\"}", 11);
                saveRule(ruleRepo, RuleType.DEVICE, "{\"flag\": \"Ventilator\",  \"required\": \"ventilator\"}", 11);

                // Isolation Rules (priority 10 → 7, strictest first)
                // expressionJson format: {"flag": "<IsolationFlag>", "required": "<bedAttribute>"}
                saveRule(ruleRepo, RuleType.ISOLATION, "{\"flag\": \"Airborne\", \"required\": \"negativepressure\"}", 10);
                saveRule(ruleRepo, RuleType.ISOLATION, "{\"flag\": \"Droplet\",  \"required\": \"singleroom\"}", 9);
                saveRule(ruleRepo, RuleType.ISOLATION, "{\"flag\": \"Contact\",  \"required\": \"singleroom\"}", 8);
                saveRule(ruleRepo, RuleType.ISOLATION, "{\"flag\": \"None\",     \"required\": \"standard\"}", 7);


                // Specialty Rules (priority 9 → 7)
                // expressionJson format: {"unit": "<unitName>"}
                saveRule(ruleRepo, RuleType.SPECIALTY, "{\"unit\": \"ICU\"}", 9);
                saveRule(ruleRepo, RuleType.SPECIALTY, "{\"unit\": \"MedSurg\"}", 8);
                saveRule(ruleRepo, RuleType.SPECIALTY, "{\"unit\": \"Pediatric\"}", 8);
                saveRule(ruleRepo, RuleType.SPECIALTY, "{\"unit\": \"Maternity\"}", 8);
                saveRule(ruleRepo, RuleType.SPECIALTY, "{\"unit\": \"StepDown\"}", 7);

                // Age Rules — defines which unit is required for each age group
                // expressionJson format: {"minAge": x, "maxAge": y, "requiredUnit": "<unit>"}
                saveRule(ruleRepo, RuleType.AGE, "{\"maxAge\": 17, \"requiredUnit\": \"Pediatric\"}", 9);
                saveRule(ruleRepo, RuleType.AGE, "{\"minAge\": 18, \"maxAge\": 120, \"requiredUnit\": \"Adult\"}", 8);

                // LAMA Rule — allowedUnits is a JSON array of permitted unit names
                saveRule(ruleRepo, RuleType.LAMA, "{\"flag\": \"LAMA\", \"allowedUnits\": [\"ICU\", \"StepDown\", \"MedSurg\"]}", 6);

                // Gender Rule — policy "SameGenderOnly" enforces room gender matching
                saveRule(ruleRepo, RuleType.GENDER, "{\"policy\": \"SameGenderOnly\"}", 7);

                System.out.println("--- Routing Rules Initialized ---");
            }

            // Only seed if cohort_group table is empty
            if (cohortRepo.count() == 0) {

                // Each cohort is linked to a ruleId (1-based, matches insertion order above)
                // Device cohorts (rule IDs 1–4)
                saveCohort(cohortRepo, 1,  "Bariatric Cohort",          "Beds with bariatric equipment");
                saveCohort(cohortRepo, 2,  "Telemetry Cohort",          "Beds with cardiac monitoring");
                saveCohort(cohortRepo, 3,  "Pediatric Crib Cohort",     "Beds with pediatric cribs");
                saveCohort(cohortRepo, 4,  "Ventilator Cohort",         "Beds with mechanical ventilator support");

                // Isolation cohorts (rule IDs 5–8)
                saveCohort(cohortRepo, 5,  "Airborne Isolation Cohort", "Negative pressure rooms");
                saveCohort(cohortRepo, 6,  "Droplet Isolation Cohort",  "Single rooms for droplet patients");
                saveCohort(cohortRepo, 7,  "Contact Isolation Cohort",  "Single rooms for contact patients");
                saveCohort(cohortRepo, 8,  "General Ward Cohort",       "Standard beds");

                // Specialty cohorts (rule IDs 9–13)
                saveCohort(cohortRepo, 9,  "ICU Cohort",                "Critical care beds");
                saveCohort(cohortRepo, 10, "MedSurg Cohort",            "Medical surgical beds");
                saveCohort(cohortRepo, 11, "Pediatric Cohort",          "Beds for patients under 18");
                saveCohort(cohortRepo, 12, "Maternity Cohort",          "Labor and delivery beds");
                saveCohort(cohortRepo, 13, "StepDown Cohort",           "Step-down unit beds");

                // Age cohorts (rule IDs 14–15)
                saveCohort(cohortRepo, 14, "Pediatric Age Cohort",      "Patients aged 0 to 17");
                saveCohort(cohortRepo, 15, "Adult Age Cohort",          "Patients aged 18 and above");

                // LAMA cohort (rule ID 16)
                saveCohort(cohortRepo, 16, "LAMA Supervised Cohort",    "LAMA patients in monitored units only");

                // Gender cohort (rule ID 17)
                saveCohort(cohortRepo, 17, "Gender-Segregated Cohort",  "Same gender rooms only");

                System.out.println("--- Cohort Groups Initialized ---");
            }
        };
    }

    /**
     * Helper to build and save a RoutingRule entity.
     * All seeded rules are set to STATUS_ACTIVE by default.
     */
    private void saveRule(RoutingRuleRepository repo, String type, String json, int priority) {
        RoutingRule rule = new RoutingRule();
        rule.setRuleType(type);
        rule.setExpressionJson(json);// JSON string parsed at runtime by RoutingService
        rule.setPriority(priority);
        rule.setStatus(RuleType.STATUS_ACTIVE);
        repo.save(rule);
    }

    /**
     * Helper to build and save a CohortGroup entity.
     * ruleId links this cohort to its corresponding RoutingRule.
     */
    private void saveCohort(CohortGroupRepository repo, int ruleId, String label, String notes) {
        CohortGroup cohort = new CohortGroup();
        cohort.setRuleId(ruleId); // Foreign reference to routing_rule.rule_id
        cohort.setLabel(label);
        cohort.setNotes(notes);
        repo.save(cohort);
    }
}