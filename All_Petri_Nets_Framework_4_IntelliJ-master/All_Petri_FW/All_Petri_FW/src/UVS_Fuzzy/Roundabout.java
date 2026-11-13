package UVS_Fuzzy;

import java.util.ArrayList;
import Components.Activation;
import Components.Condition;
import Components.GuardMapping;
import Components.PetriNet;
import Components.PetriNetWindow;
import Components.PetriTransition;
import DataObjects.DataFuzzy;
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

public class Roundabout {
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
        pn.PetriNetName = "Roundabout";
        pn.NetworkPort = 1086;

        FLRS flrsMove = new FLRS(new FV(FZ.NL), new FV(FZ.NM), new FV(FZ.ZR), new FV(FZ.PM), new FV(FZ.PL));
        FLRS flrsPlus = new FLRS(
                new FV(FZ.NL, FZ.NL, FZ.NL, FZ.NM, FZ.ZR),
                new FV(FZ.NL, FZ.NL, FZ.NM, FZ.ZR, FZ.PM),
                new FV(FZ.NL, FZ.NM, FZ.ZR, FZ.PM, FZ.PL),
                new FV(FZ.NM, FZ.ZR, FZ.PM, FZ.PL, FZ.PL),
                new FV(FZ.ZR, FZ.PM, FZ.PL, FZ.PL, FZ.PL)
        );

        DataFuzzy pi1 = new DataFuzzy(); pi1.SetName("P_i1"); pn.PlaceList.add(pi1); // Primeste din Exit Lane 2
        DataFuzzy pi2 = new DataFuzzy(); pi2.SetName("P_i2"); pn.PlaceList.add(pi2);
        DataFuzzy pi3 = new DataFuzzy(); pi3.SetName("P_i3"); pn.PlaceList.add(pi3);

        DataFuzzy L1 = new DataFuzzy(); L1.SetName("L1"); pn.PlaceList.add(L1);
        DataFuzzy L2 = new DataFuzzy(); L2.SetName("L2"); pn.PlaceList.add(L2);
        DataFuzzy L3 = new DataFuzzy(); L3.SetName("L3"); pn.PlaceList.add(L3);

        DataFuzzy L1L2 = new DataFuzzy(); L1L2.SetName("L1L2"); pn.PlaceList.add(L1L2);
        DataFuzzy T5in = new DataFuzzy(); T5in.SetName("T5_in"); pn.PlaceList.add(T5in);

        DataFuzzy E1 = new DataFuzzy(); E1.SetName("E1"); pn.PlaceList.add(E1);
        DataFuzzy E2 = new DataFuzzy(); E2.SetName("E2"); pn.PlaceList.add(E2);
        DataFuzzy E3 = new DataFuzzy(); E3.SetName("E3"); pn.PlaceList.add(E3);

        DataFuzzy pout1 = new DataFuzzy(); pout1.SetName("P_out1"); pn.PlaceList.add(pout1);
        DataFuzzy pout2 = new DataFuzzy(); pout2.SetName("P_out2"); pn.PlaceList.add(pout2);

        DataTransfer pout3 = new DataTransfer(); pout3.SetName("P_out3");
        pout3.Value = new TransferOperation("localhost", "1082", "P_R"); // Se intoarce in Lane 2
        pn.PlaceList.add(pout3);

        DataFuzzy p033 = new DataFuzzy(); p033.SetName("p033"); p033.SetValue(new Fuzzy(0.33F)); p033.Printable = false;
        pn.ConstantPlaceList.add(p033);

        // T1, T2, T3 - intrari (FLRS Move)
        PetriTransition t1 = new PetriTransition(pn); t1.TransitionName = "t1"; t1.InputPlaceName.add("P_i1");
        GuardMapping grd1 = new GuardMapping(); grd1.condition = new Condition(t1, "P_i1", TransitionCondition.NotNull);
        grd1.Activations.add(new Activation(t1, flrsMove, weighted("P_i1"), TransitionOperation.FLRS, names("L1")));
        t1.GuardMappingList.add(grd1); pn.Transitions.add(t1);

        PetriTransition t2 = new PetriTransition(pn); t2.TransitionName = "t2"; t2.InputPlaceName.add("P_i2");
        GuardMapping grd2 = new GuardMapping(); grd2.condition = new Condition(t2, "P_i2", TransitionCondition.NotNull);
        grd2.Activations.add(new Activation(t2, flrsMove, weighted("P_i2"), TransitionOperation.FLRS, names("L2")));
        t2.GuardMappingList.add(grd2); pn.Transitions.add(t2);

        PetriTransition t3 = new PetriTransition(pn); t3.TransitionName = "t3"; t3.InputPlaceName.add("P_i3");
        GuardMapping grd3 = new GuardMapping(); grd3.condition = new Condition(t3, "P_i3", TransitionCondition.NotNull);
        grd3.Activations.add(new Activation(t3, flrsMove, weighted("P_i3"), TransitionOperation.FLRS, names("L3")));
        t3.GuardMappingList.add(grd3); pn.Transitions.add(t3);

        // T4 (L1 + L2 -> L1L2)
        PetriTransition t4 = new PetriTransition(pn);
        t4.TransitionName = "t4";
        t4.InputPlaceName.add("L1");
        t4.InputPlaceName.add("L2");
        Condition c4a = new Condition(t4, "L1", TransitionCondition.NotNull);
        Condition c4b = new Condition(t4, "L2", TransitionCondition.NotNull);
        c4a.SetNextCondition(LogicConnector.OR, c4b);
        GuardMapping grd4 = new GuardMapping();
        grd4.condition = c4a;

        ArrayList<PlaceNameWithWeight> in4 = new ArrayList<>();
        in4.add(new PlaceNameWithWeight("L1", 1F));
        in4.add(new PlaceNameWithWeight("L2", 1F));
        ArrayList<String> out4 = new ArrayList<>(); out4.add("L1L2");
        grd4.Activations.add(new Activation(t4, flrsPlus, in4, TransitionOperation.FLRS, out4));
        t4.GuardMappingList.add(grd4); pn.Transitions.add(t4);

        // T_sum (L1L2 + L3 -> T5_in)
        PetriTransition tsum = new PetriTransition(pn);
        tsum.TransitionName = "tsum"; tsum.InputPlaceName.add("L1L2");
        tsum.InputPlaceName.add("L3");
        Condition csa = new Condition(tsum, "L1L2", TransitionCondition.NotNull);
        Condition csb = new Condition(tsum, "L3", TransitionCondition.NotNull);
        csa.SetNextCondition(LogicConnector.OR, csb);
        GuardMapping grdsum = new GuardMapping();
        grdsum.condition = csa;
        ArrayList<PlaceNameWithWeight> ins = new ArrayList<>();
        ins.add(new PlaceNameWithWeight("L1L2", 1F));
        ins.add(new PlaceNameWithWeight("L3", 1F));
        ArrayList<String> outs = new ArrayList<>(); outs.add("T5_in");
        grdsum.Activations.add(new Activation(tsum, flrsPlus, ins, TransitionOperation.FLRS, outs));
        tsum.GuardMappingList.add(grdsum); pn.Transitions.add(tsum);


        // T5 (Split: T5_in -> E1, E2, E3 Prod-Fuzzy cu ponderea 0.33)
        PetriTransition t5 = new PetriTransition(pn);
        t5.TransitionName = "T5";
        t5.InputPlaceName.add("T5_in");

        GuardMapping grd5 = new GuardMapping();
        grd5.condition = new Condition(t5, "T5_in", TransitionCondition.NotNull);

        // Definim T5_in impreuna cu ponderea sa de inmultire (0.33F)
        ArrayList<PlaceNameWithWeight> in5 = new ArrayList<>();
        in5.add(new PlaceNameWithWeight("T5_in", 0.33F));

        ArrayList<String> out5 = new ArrayList<>();
        out5.add("E1");
        out5.add("E2");
        out5.add("E3");

        // Folosim constructorul pentru Prod_Fuzzy asa cum este mapat in metoda interna
        grd5.Activations.add(new Activation(t5, null, in5, TransitionOperation.Prod_Fuzzy, out5));

        t5.GuardMappingList.add(grd5);
        pn.Transitions.add(t5);
        // T6, T7, T8
        PetriTransition t6 = new PetriTransition(pn); t6.TransitionName = "t6"; t6.InputPlaceName.add("E1");
        GuardMapping grd6 = new GuardMapping(); grd6.condition = new Condition(t6, "E1", TransitionCondition.NotNull);
        grd6.Activations.add(new Activation(t6, flrsMove, weighted("E1"), TransitionOperation.FLRS, names("P_out1")));
        t6.GuardMappingList.add(grd6); pn.Transitions.add(t6);

        PetriTransition t7 = new PetriTransition(pn); t7.TransitionName = "t7"; t7.InputPlaceName.add("E2");
        GuardMapping grd7 = new GuardMapping(); grd7.condition = new Condition(t7, "E2", TransitionCondition.NotNull);
        grd7.Activations.add(new Activation(t7, flrsMove, weighted("E2"), TransitionOperation.FLRS, names("P_out2")));
        t7.GuardMappingList.add(grd7); pn.Transitions.add(t7);

        PetriTransition t8 = new PetriTransition(pn); t8.TransitionName = "t8"; t8.InputPlaceName.add("E3");
        GuardMapping grd8 = new GuardMapping(); grd8.condition = new Condition(t8, "E3", TransitionCondition.NotNull);
        grd8.Activations.add(new Activation(t8, "E3", TransitionOperation.SendOverNetwork, "P_out3"));
        t8.GuardMappingList.add(grd8); pn.Transitions.add(t8);

        System.out.println("Roundabout started \n ------------------------------");
        pn.Delay = 2000;
        PetriNetWindow frame = new PetriNetWindow(false); frame.petriNet = pn; frame.setVisible(true);
    }
}