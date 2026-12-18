-- Hiilikädenjälki "Hyödyntäminen energiana" is no longer used.

alter table energiatodistus
    drop column is$hiilikadenjalki$rakennus$hyodyntaminen_energiana,
    drop column is$hiilikadenjalki$rakennuspaikka$hyodyntaminen_energiana;

alter table audit.energiatodistus
    drop column is$hiilikadenjalki$rakennus$hyodyntaminen_energiana,
    drop column is$hiilikadenjalki$rakennuspaikka$hyodyntaminen_energiana;

call audit.create_audit_procedure('energiatodistus'::name);
