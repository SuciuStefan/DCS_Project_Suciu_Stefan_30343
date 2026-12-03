package UVS_Fuzzy;

import java.util.ArrayList;

import Components.Activation;
import Components.Condition;
import Components.GuardMapping;
import Components.PetriNet;
import Components.PetriNetWindow;
import Components.PetriTransition;
import DataObjects.DataFuzzy;
import DataObjects.DataInteger;
import DataObjects.DataTransfer;
import DataOnly.FLRS;
import DataOnly.FV;
import DataOnly.Fuzzy;
import DataOnly.PlaceNameWithWeight;
import DataOnly.TransferOperation;
import Enumerations.FZ;
import Enumerations.LogicConnector;
import Enumerations.TransitionCondition;
import Enumerations.TransitionOperation;

public class Controller4F {

    private static ArrayList<PlaceNameWithWeight> weighted(String place) {
        ArrayList<PlaceNameWithWeight> list = new ArrayList<>();
        list.add(new PlaceNameWithWeight(place, 1F));
        return list;
    }

    private static ArrayList<String> names(String place) {
        ArrayList<String> list = new ArrayList<>();
        list.add(place);
        return list;
    }

    public static void main(String[] args) {
        PetriNet pn = new PetriNet();
        pn.PetriNetName = "Controller 4 Phases";
        pn.SetName("Controller 4 Phases");
        pn.NetworkPort = 1085;

        FLRS flrsMove = new FLRS(
                new FV(FZ.NL),
                new FV(FZ.NM),
                new FV(FZ.ZR),
                new FV(FZ.PM),
                new FV(FZ.PL)
        );

        // Constante Fuzzy: Red = NL (-1.0F), Green = ZR (0.0F), Yellow = PL (1.0F)
        DataFuzzy red = new DataFuzzy();
        red.SetName("Red");
        red.SetValue(new Fuzzy(-1.0F));
        pn.ConstantPlaceList.add(red);

        DataFuzzy green = new DataFuzzy();
        green.SetName("Green");
        green.SetValue(new Fuzzy(0.0F));
        pn.ConstantPlaceList.add(green);

        DataFuzzy yellow = new DataFuzzy();
        yellow.SetName("Yellow");
        yellow.SetValue(new Fuzzy(1.0F));
        pn.ConstantPlaceList.add(yellow);

        // Locații de Stare (DataFuzzy)
        DataFuzzy ini = new DataFuzzy();
        ini.SetName("ini");
        ini.SetValue(new Fuzzy(0.0F));
        pn.PlaceList.add(ini);

        DataFuzzy r1r2r3r4 = new DataFuzzy();
        r1r2r3r4.SetName("r1r2r3r4");
        r1r2r3r4.SetValue(new Fuzzy(-1.0F));
        pn.PlaceList.add(r1r2r3r4);

        DataFuzzy g1r2r3r4 = new DataFuzzy(); g1r2r3r4.SetName("g1r2r3r4"); pn.PlaceList.add(g1r2r3r4);
        DataFuzzy y1r2r3r4 = new DataFuzzy(); y1r2r3r4.SetName("y1r2r3r4"); pn.PlaceList.add(y1r2r3r4);
        DataFuzzy r1g2r3r4 = new DataFuzzy(); r1g2r3r4.SetName("r1g2r3r4"); pn.PlaceList.add(r1g2r3r4);
        DataFuzzy r1y2r3r4 = new DataFuzzy(); r1y2r3r4.SetName("r1y2r3r4"); pn.PlaceList.add(r1y2r3r4);
        DataFuzzy r1r2g3r4 = new DataFuzzy(); r1r2g3r4.SetName("r1r2g3r4"); pn.PlaceList.add(r1r2g3r4);
        DataFuzzy r1r2y3r4 = new DataFuzzy(); r1r2y3r4.SetName("r1r2y3r4"); pn.PlaceList.add(r1r2y3r4);
        DataFuzzy r1r2r3g4 = new DataFuzzy(); r1r2r3g4.SetName("r1r2r3g4"); pn.PlaceList.add(r1r2r3g4);
        DataFuzzy r1r2r3y4 = new DataFuzzy(); r1r2r3y4.SetName("r1r2r3y4"); pn.PlaceList.add(r1r2r3y4);

        // Locații Temporizări Dinamice (DataInteger = 5)
        DataInteger d1 = new DataInteger(); d1.SetName("d1"); d1.SetValue(5); pn.PlaceList.add(d1);
        DataInteger d2 = new DataInteger(); d2.SetName("d2"); d2.SetValue(5); pn.PlaceList.add(d2);
        DataInteger d3 = new DataInteger(); d3.SetName("d3"); d3.SetValue(5); pn.PlaceList.add(d3);
        DataInteger d4 = new DataInteger(); d4.SetName("d4"); d4.SetValue(5); pn.PlaceList.add(d4);

        // Ieșiri Rețea (DataTransfer)
        DataTransfer op1 = new DataTransfer(); op1.SetName("P_TL1"); op1.Value = new TransferOperation("localhost", "1081", "P_TL"); pn.PlaceList.add(op1);
        DataTransfer op2 = new DataTransfer(); op2.SetName("P_TL2"); op2.Value = new TransferOperation("localhost", "1082", "P_TL"); pn.PlaceList.add(op2);
        DataTransfer op3 = new DataTransfer(); op3.SetName("P_TL3"); op3.Value = new TransferOperation("localhost", "1083", "P_TL"); pn.PlaceList.add(op3);
        DataTransfer op4 = new DataTransfer(); op4.SetName("P_TL4"); op4.Value = new TransferOperation("localhost", "1084", "P_TL"); pn.PlaceList.add(op4);

        // ------------------ TRANZIȚII ------------------

        // t_ini: Pornire
        PetriTransition iniT = new PetriTransition(pn);
        iniT.TransitionName = "iniT";
        GuardMapping grdIni = new GuardMapping();
        grdIni.condition = new Condition(iniT, "ini", TransitionCondition.NotNull);
        grdIni.Activations.add(new Activation(iniT, "Red", TransitionOperation.SendOverNetwork, "P_TL1"));
        grdIni.Activations.add(new Activation(iniT, "Red", TransitionOperation.SendOverNetwork, "P_TL2"));
        grdIni.Activations.add(new Activation(iniT, "Red", TransitionOperation.SendOverNetwork, "P_TL3"));
        grdIni.Activations.add(new Activation(iniT, "Red", TransitionOperation.SendOverNetwork, "P_TL4"));
        grdIni.Activations.add(new Activation(iniT, "", TransitionOperation.MakeNull, "ini"));
        iniT.GuardMappingList.add(grdIni);
        iniT.Delay = 5;
        pn.Transitions.add(iniT);

        // t1: r1r2r3r4 -> g1r2r3r4
        PetriTransition t1 = new PetriTransition(pn);
        t1.TransitionName = "t1";
        t1.InputPlaceName.add("r1r2r3r4");
        GuardMapping grdT1 = new GuardMapping();
        grdT1.condition = new Condition(t1, "r1r2r3r4", TransitionCondition.NotNull);
        grdT1.Activations.add(new Activation(t1, flrsMove, weighted("r1r2r3r4"), TransitionOperation.FLRS, names("g1r2r3r4")));
        grdT1.Activations.add(new Activation(t1, "Green", TransitionOperation.SendOverNetwork, "P_TL1"));
        t1.GuardMappingList.add(grdT1);
        t1.Delay = 5;
        pn.Transitions.add(t1);

        // t2: g1r2r3r4 -> y1r2r3r4 (DynamicDelay d1)
        PetriTransition t2 = new PetriTransition(pn);
        t2.TransitionName = "t2";
        t2.InputPlaceName.add("g1r2r3r4");
        t2.InputPlaceName.add("d1");
        Condition c2a = new Condition(t2, "g1r2r3r4", TransitionCondition.NotNull);
        Condition c2b = new Condition(t2, "d1", TransitionCondition.NotNull);
        c2a.SetNextCondition(LogicConnector.AND, c2b);
        GuardMapping grdT2 = new GuardMapping();
        grdT2.condition = c2a;
        grdT2.Activations.add(new Activation(t2, flrsMove, weighted("g1r2r3r4"), TransitionOperation.FLRS, names("y1r2r3r4")));
        grdT2.Activations.add(new Activation(t2, "Yellow", TransitionOperation.SendOverNetwork, "P_TL1"));
        grdT2.Activations.add(new Activation(t2, "d1", TransitionOperation.Move, "d1"));
        grdT2.Activations.add(new Activation(t2, "d1", TransitionOperation.DynamicDelay, ""));
        t2.GuardMappingList.add(grdT2);
        t2.Delay = 5;
        pn.Transitions.add(t2);

        // t3: y1r2r3r4 -> r1g2r3r4
        PetriTransition t3 = new PetriTransition(pn);
        t3.TransitionName = "t3";
        t3.InputPlaceName.add("y1r2r3r4");
        GuardMapping grdT3 = new GuardMapping();
        grdT3.condition = new Condition(t3, "y1r2r3r4", TransitionCondition.NotNull);
        grdT3.Activations.add(new Activation(t3, flrsMove, weighted("y1r2r3r4"), TransitionOperation.FLRS, names("r1g2r3r4")));
        grdT3.Activations.add(new Activation(t3, "Red", TransitionOperation.SendOverNetwork, "P_TL1"));
        grdT3.Activations.add(new Activation(t3, "Green", TransitionOperation.SendOverNetwork, "P_TL2"));
        t3.GuardMappingList.add(grdT3);
        t3.Delay = 5;
        pn.Transitions.add(t3);

        // t4: r1g2r3r4 -> r1y2r3r4 (DynamicDelay d2)
        PetriTransition t4 = new PetriTransition(pn);
        t4.TransitionName = "t4";
        t4.InputPlaceName.add("r1g2r3r4");
        t4.InputPlaceName.add("d2");
        Condition c4a = new Condition(t4, "r1g2r3r4", TransitionCondition.NotNull);
        Condition c4b = new Condition(t4, "d2", TransitionCondition.NotNull);
        c4a.SetNextCondition(LogicConnector.AND, c4b);
        GuardMapping grdT4 = new GuardMapping();
        grdT4.condition = c4a;
        grdT4.Activations.add(new Activation(t4, flrsMove, weighted("r1g2r3r4"), TransitionOperation.FLRS, names("r1y2r3r4")));
        grdT4.Activations.add(new Activation(t4, "Yellow", TransitionOperation.SendOverNetwork, "P_TL2"));
        grdT4.Activations.add(new Activation(t4, "d2", TransitionOperation.Move, "d2"));
        grdT4.Activations.add(new Activation(t4, "d2", TransitionOperation.DynamicDelay, ""));
        t4.GuardMappingList.add(grdT4);
        t4.Delay = 5;
        pn.Transitions.add(t4);

        // t5: r1y2r3r4 -> r1r2g3r4
        PetriTransition t5 = new PetriTransition(pn);
        t5.TransitionName = "t5";
        t5.InputPlaceName.add("r1y2r3r4");
        GuardMapping grdT5 = new GuardMapping();
        grdT5.condition = new Condition(t5, "r1y2r3r4", TransitionCondition.NotNull);
        grdT5.Activations.add(new Activation(t5, flrsMove, weighted("r1y2r3r4"), TransitionOperation.FLRS, names("r1r2g3r4")));
        grdT5.Activations.add(new Activation(t5, "Red", TransitionOperation.SendOverNetwork, "P_TL2"));
        grdT5.Activations.add(new Activation(t5, "Green", TransitionOperation.SendOverNetwork, "P_TL3"));
        t5.GuardMappingList.add(grdT5);
        t5.Delay = 5;
        pn.Transitions.add(t5);

        // t6: r1r2g3r4 -> r1r2y3r4 (DynamicDelay d3)
        PetriTransition t6 = new PetriTransition(pn);
        t6.TransitionName = "t6";
        t6.InputPlaceName.add("r1r2g3r4");
        t6.InputPlaceName.add("d3");
        Condition c6a = new Condition(t6, "r1r2g3r4", TransitionCondition.NotNull);
        Condition c6b = new Condition(t6, "d3", TransitionCondition.NotNull);
        c6a.SetNextCondition(LogicConnector.AND, c6b);
        GuardMapping grdT6 = new GuardMapping();
        grdT6.condition = c6a;
        grdT6.Activations.add(new Activation(t6, flrsMove, weighted("r1r2g3r4"), TransitionOperation.FLRS, names("r1r2y3r4")));
        grdT6.Activations.add(new Activation(t6, "Yellow", TransitionOperation.SendOverNetwork, "P_TL3"));
        grdT6.Activations.add(new Activation(t6, "d3", TransitionOperation.Move, "d3"));
        grdT6.Activations.add(new Activation(t6, "d3", TransitionOperation.DynamicDelay, ""));
        t6.GuardMappingList.add(grdT6);
        t6.Delay = 5;
        pn.Transitions.add(t6);

        // t7: r1r2y3r4 -> r1r2r3g4
        PetriTransition t7 = new PetriTransition(pn);
        t7.TransitionName = "t7";
        t7.InputPlaceName.add("r1r2y3r4");
        GuardMapping grdT7 = new GuardMapping();
        grdT7.condition = new Condition(t7, "r1r2y3r4", TransitionCondition.NotNull);
        grdT7.Activations.add(new Activation(t7, flrsMove, weighted("r1r2y3r4"), TransitionOperation.FLRS, names("r1r2r3g4")));
        grdT7.Activations.add(new Activation(t7, "Red", TransitionOperation.SendOverNetwork, "P_TL3"));
        grdT7.Activations.add(new Activation(t7, "Green", TransitionOperation.SendOverNetwork, "P_TL4"));
        t7.GuardMappingList.add(grdT7);
        t7.Delay = 5;
        pn.Transitions.add(t7);

        // t8: r1r2r3g4 -> r1r2r3y4 (DynamicDelay d4)
        PetriTransition t8 = new PetriTransition(pn);
        t8.TransitionName = "t8";
        t8.InputPlaceName.add("r1r2r3g4");
        t8.InputPlaceName.add("d4");
        Condition c8a = new Condition(t8, "r1r2r3g4", TransitionCondition.NotNull);
        Condition c8b = new Condition(t8, "d4", TransitionCondition.NotNull);
        c8a.SetNextCondition(LogicConnector.AND, c8b);
        GuardMapping grdT8 = new GuardMapping();
        grdT8.condition = c8a;
        grdT8.Activations.add(new Activation(t8, flrsMove, weighted("r1r2r3g4"), TransitionOperation.FLRS, names("r1r2r3y4")));
        grdT8.Activations.add(new Activation(t8, "Yellow", TransitionOperation.SendOverNetwork, "P_TL4"));
        grdT8.Activations.add(new Activation(t8, "d4", TransitionOperation.Move, "d4"));
        grdT8.Activations.add(new Activation(t8, "d4", TransitionOperation.DynamicDelay, ""));
        t8.GuardMappingList.add(grdT8);
        t8.Delay = 5;
        pn.Transitions.add(t8);

        // t9: r1r2r3y4 -> r1r2r3r4 (Închidere ciclu)
        PetriTransition t9 = new PetriTransition(pn);
        t9.TransitionName = "t9";
        t9.InputPlaceName.add("r1r2r3y4");
        GuardMapping grdT9 = new GuardMapping();
        grdT9.condition = new Condition(t9, "r1r2r3y4", TransitionCondition.NotNull);
        grdT9.Activations.add(new Activation(t9, flrsMove, weighted("r1r2r3y4"), TransitionOperation.FLRS, names("r1r2r3r4")));
        grdT9.Activations.add(new Activation(t9, "Red", TransitionOperation.SendOverNetwork, "P_TL4"));
        t9.GuardMappingList.add(grdT9);
        t9.Delay = 5;
        pn.Transitions.add(t9);

        System.out.println("Controller 4 Phases started \n ------------------------------");
        pn.Delay = 2000;

        PetriNetWindow frame = new PetriNetWindow(false);
        frame.petriNet = pn;
        frame.setVisible(true);
    }
}