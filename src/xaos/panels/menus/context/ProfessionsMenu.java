package xaos.panels.menus.context;

import java.awt.Color;
import java.util.ArrayList;

import xaos.actions.ActionPriorityManagerItem;
import xaos.data.CitizenGroupData;
import xaos.data.CitizenGroups;
import xaos.main.Game;
import xaos.main.World;
import xaos.panels.CommandPanel;
import xaos.panels.menus.SmartMenu;
import xaos.tiles.entities.living.Citizen;
import xaos.tiles.entities.living.LivingEntity;
import xaos.tiles.entities.living.LivingEntityManager;
import xaos.tiles.entities.living.LivingEntityManagerItem;
import xaos.utils.Messages;
import xaos.utils.UtilsIniHeaders;
import xaos.actions.ActionPriorityManager;

/**
 * Menu entries for the professions of villagers and job groups
 */
public final class ProfessionsMenu {

    private ProfessionsMenu() {
    }

    public static SmartMenu createProfessionsMenu(int iCitizenID) {
        if (iCitizenID == -1) {
            return null;
        }
        LivingEntity le = World.getLivingEntityByID(iCitizenID);
        if (le == null) {
            return null;
        }
        LivingEntityManagerItem lemi = LivingEntityManager.getItem(le.getIniHeader());
        if (lemi == null || lemi.getType() != LivingEntity.TYPE_CITIZEN) {
            return null;
        }

        ArrayList<String> alPriorities = ActionPriorityManager.getPrioritiesList();
        if (alPriorities == null || alPriorities.size() == 0) {
            return null;
        }

        Citizen cit = (Citizen) le;

        SmartMenu smProfessionsMenu = new SmartMenu(SmartMenu.TYPE_MENU, "Professions", null, null, null); //$NON-NLS-1$

        // Añadimos el enable todo/disable todo
        SmartMenu smAux = new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Container.3"), null, CommandPanel.COMMAND_PROFESSIONS_ENABLE_ALL, Integer.toString(iCitizenID), null, null, Color.GREEN); //$NON-NLS-1$
        smAux.setIcon("iconenableall"); //$NON-NLS-1$
        smProfessionsMenu.addItem(smAux);
        smAux = new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Container.4"), null, CommandPanel.COMMAND_PROFESSIONS_DISABLE_ALL, Integer.toString(iCitizenID), null, null, Color.ORANGE); //$NON-NLS-1$
        smAux.setIcon("icondisableall"); //$NON-NLS-1$
        smProfessionsMenu.addItem(smAux);

        // Añadimos 1 linea por cada priority (para poner/quitar)
        for (int i = 0; i < alPriorities.size(); i++) {
            ActionPriorityManagerItem apmi = ActionPriorityManager.getItem(alPriorities.get(i));
            if (apmi != null) {
                if (cit.getCitizenData().containsDeniedJob(alPriorities.get(i))) {
                    smAux = new SmartMenu(SmartMenu.TYPE_ITEM, apmi.getName(), null, CommandPanel.COMMAND_PROFESSIONS_ENABLE_ITEM, Integer.toString(iCitizenID), alPriorities.get(i), null, Color.GREEN);
                } else {
                    smAux = new SmartMenu(SmartMenu.TYPE_ITEM, apmi.getName(), null, CommandPanel.COMMAND_PROFESSIONS_DISABLE_ITEM, Integer.toString(iCitizenID), alPriorities.get(i), null, Color.ORANGE);
                }
                smAux.setIcon(apmi.getIcon().getIniHeader());
                smProfessionsMenu.addItem(smAux);
            }
        }

        return smProfessionsMenu;
    }

    public static SmartMenu createJobGroupPanelMenu(int iGroupID) {
        if (iGroupID < 0 || iGroupID >= CitizenGroups.MAX_GROUPS) {
            return null;
        }

        CitizenGroupData cgd = Game.getWorld().getCitizenGroups().getGroup(iGroupID);
        if (cgd == null) {
            return null;
        }

        ArrayList<String> alPriorities = ActionPriorityManager.getPrioritiesList();
        if (alPriorities == null || alPriorities.size() == 0) {
            return null;
        }

        SmartMenu smJobGroupMenu = new SmartMenu(SmartMenu.TYPE_MENU, "Job group", null, null, null); //$NON-NLS-1$

        // Añadimos el enable todo/disable todo
        SmartMenu smAux = new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Container.3"), null, CommandPanel.COMMAND_JOB_GROUP_ENABLE_ALL, Integer.toString(iGroupID), null, null, Color.GREEN); //$NON-NLS-1$
        smAux.setIcon("iconenableall"); //$NON-NLS-1$
        smJobGroupMenu.addItem(smAux);
        smAux = new SmartMenu(SmartMenu.TYPE_ITEM, Messages.getString("Container.4"), null, CommandPanel.COMMAND_JOB_GROUP_DISABLE_ALL, Integer.toString(iGroupID), null, null, Color.ORANGE); //$NON-NLS-1$
        smAux.setIcon("icondisableall"); //$NON-NLS-1$
        smJobGroupMenu.addItem(smAux);

        // Añadimos 1 linea por cada priority (para poner/quitar)
        for (int i = 0; i < alPriorities.size(); i++) {
            ActionPriorityManagerItem apmi = ActionPriorityManager.getItem(alPriorities.get(i));
            if (apmi != null) {
                if (cgd.containsDeniedJob(UtilsIniHeaders.getIntIniHeader(alPriorities.get(i)))) {
                    smAux = new SmartMenu(SmartMenu.TYPE_ITEM, apmi.getName(), null, CommandPanel.COMMAND_JOB_GROUP_ENABLE_ITEM, Integer.toString(iGroupID), alPriorities.get(i), null, Color.GREEN);
                } else {
                    smAux = new SmartMenu(SmartMenu.TYPE_ITEM, apmi.getName(), null, CommandPanel.COMMAND_JOB_GROUP_DISABLE_ITEM, Integer.toString(iGroupID), alPriorities.get(i), null, Color.ORANGE);
                }
                smAux.setIcon(apmi.getIcon().getIniHeader());
                smJobGroupMenu.addItem(smAux);
            }
        }

        return smJobGroupMenu;
    }

    public static boolean regenerateProfessionsPanelMenu(SmartMenu menuProfessions, int iCitizenID) {
        if (menuProfessions == null || menuProfessions.getItems() == null) {
            return false;
        }

        if (iCitizenID == -1) {
            return false;
        }
        LivingEntity le = World.getLivingEntityByID(iCitizenID);
        if (le == null) {
            return false;
        }
        LivingEntityManagerItem lemi = LivingEntityManager.getItem(le.getIniHeader());
        if (lemi == null || lemi.getType() != LivingEntity.TYPE_CITIZEN) {
            return false;
        }

        Citizen cit = (Citizen) le;

        ArrayList<String> alPriorities = ActionPriorityManager.getPrioritiesList();
        if (alPriorities == null || alPriorities.size() == 0) {
            return false;
        }

        for (int i = 0; i < menuProfessions.getItems().size(); i++) {
            if (menuProfessions.getItems().get(i).getCommand() != null) {
                if (menuProfessions.getItems().get(i).getCommand().equals(CommandPanel.COMMAND_PROFESSIONS_ENABLE_ITEM)) {
                    if (!cit.getCitizenData().containsDeniedJob(menuProfessions.getItems().get(i).getParameter2())) {
                        menuProfessions.getItems().get(i).setCommand(CommandPanel.COMMAND_PROFESSIONS_DISABLE_ITEM);
                    }
                } else if (menuProfessions.getItems().get(i).getCommand().equals(CommandPanel.COMMAND_PROFESSIONS_DISABLE_ITEM)) {
                    if (cit.getCitizenData().containsDeniedJob(menuProfessions.getItems().get(i).getParameter2())) {
                        menuProfessions.getItems().get(i).setCommand(CommandPanel.COMMAND_PROFESSIONS_ENABLE_ITEM);
                    }
                }
            }
        }

        return true;
    }

    public static boolean regenerateJobGroupPanelMenu(SmartMenu menuProfessions, int iGroupID) {
        if (menuProfessions == null || menuProfessions.getItems() == null) {
            return false;
        }

        if (iGroupID < 0 || iGroupID >= CitizenGroups.MAX_GROUPS) {
            return false;
        }

        CitizenGroupData cgd = Game.getWorld().getCitizenGroups().getGroup(iGroupID);
        if (cgd == null) {
            return false;
        }

        for (int i = 0; i < menuProfessions.getItems().size(); i++) {
            if (menuProfessions.getItems().get(i).getCommand() != null) {
                if (menuProfessions.getItems().get(i).getCommand().equals(CommandPanel.COMMAND_JOB_GROUP_ENABLE_ITEM)) {
                    if (!cgd.containsDeniedJob(UtilsIniHeaders.getIntIniHeader(menuProfessions.getItems().get(i).getParameter2()))) {
                        menuProfessions.getItems().get(i).setCommand(CommandPanel.COMMAND_JOB_GROUP_DISABLE_ITEM);
                    }
                } else if (menuProfessions.getItems().get(i).getCommand().equals(CommandPanel.COMMAND_JOB_GROUP_DISABLE_ITEM)) {
                    if (cgd.containsDeniedJob(UtilsIniHeaders.getIntIniHeader(menuProfessions.getItems().get(i).getParameter2()))) {
                        menuProfessions.getItems().get(i).setCommand(CommandPanel.COMMAND_JOB_GROUP_ENABLE_ITEM);
                    }
                }
            }
        }

        return true;
    }
}
