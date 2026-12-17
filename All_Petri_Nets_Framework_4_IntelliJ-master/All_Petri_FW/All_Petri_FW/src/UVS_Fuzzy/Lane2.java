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

public class Lane2 {
    static final int LANE = 2;

    private static ArrayList<PlaceNameWithWeight> weighted(String... places) {
        ArrayList<PlaceNameWithWeight> list = new ArrayList<>();
        for (String place : places) {
            list.add(new PlaceNameWithWeight(place, 1F));
        }
        return list;
    }

    private static ArrayList<String> names(String place) {
        ArrayList<String> list = new ArrayList<>();
        list.add(place);
        return list;
    }

    public static PetriNet buildNet() {
        PetriNet pn = new PetriNet();
        pn.PetriNetName = "Lane " + LANE;
        pn.NetworkPort = 1080 + LANE;

        // P_R primeste de la Pin 2, P_st primeste de la Alley (1087)
        DataFuzzy p_r = new DataFuzzy(); p_r.SetName("P_R"); pn.PlaceList.add(p_r);
        DataFuzzy p_st = new DataFuzzy(); p_st.SetName("P_st"); pn.PlaceList.add(p_st);

        DataFuzzy p_l = new DataFuzzy(); p_l.SetName("P_l"); pn.PlaceList.add(p_l);
        DataFuzzy p_tl = new DataFuzzy(); p_tl.SetName("P_TL"); pn.PlaceList.add(p_tl);
        DataFuzzy p_o = new DataFuzzy(); p_o.SetName("P_o"); pn.PlaceList.add(p_o);

        DataTransfer p_out = new DataTransfer(); p_out.SetName("P_out");
        p_out.Value = new TransferOperation("localhost", "1080", "P_I" + LANE);
        pn.PlaceList.add(p_out);

        // Exit Lane 2: primeste din Intersection 1 (P_o2) si imparte intre AlleyOut si Pin 2
        DataFuzzy p_o_exit = new DataFuzzy(); p_o_exit.SetName("P_o" + LANE); pn.PlaceList.add(p_o_exit);
        DataFuzzy p_s1 = new DataFuzzy(); p_s1.SetName("P_s1"); pn.PlaceList.add(p_s1);
        DataFuzzy p_s2 = new DataFuzzy(); p_s2.SetName("P_s2"); pn.PlaceList.add(p_s2);

        DataTransfer p_exit_alley = new DataTransfer(); p_exit_alley.SetName("P_Exit_Alley");
        p_exit_alley.Value = new TransferOperation("localhost", "1089", "P_i");
        pn.PlaceList.add(p_exit_alley);

        DataTransfer p_exit_pin2 = new DataTransfer(); p_exit_pin2.SetName("P_Exit_Pin2");
        p_exit_pin2.Value = new TransferOperation("localhost", "1093", "P_i");
        pn.PlaceList.add(p_exit_pin2);

        DataFuzzy green = new DataFuzzy(); green.SetName("green");
        green.SetValue(new Fuzzy(0.0F));
        pn.ConstantPlaceList.add(green);

        DataFuzzy c050 = new DataFuzzy(); c050.SetName("c050");
        c050.SetValue(new Fuzzy(0.50F));
        pn.ConstantPlaceList.add(c050);

        FLRS flrsMove = new FLRS(new FV(FZ.NL), new FV(FZ.NM), new FV(FZ.ZR), new FV(FZ.PM), new FV(FZ.PL));
        FLRS flrsPlus = new FLRS(
                new FV(FZ.NL, FZ.NL, FZ.NL, FZ.NM, FZ.ZR),
                new FV(FZ.NL, FZ.NL, FZ.NM, FZ.ZR, FZ.PM),
                new FV(FZ.NL, FZ.NM, FZ.ZR, FZ.PM, FZ.PL),
                new FV(FZ.NM, FZ.ZR, FZ.PM, FZ.PL, FZ.PL),
                new FV(FZ.ZR, FZ.PM, FZ.PL, FZ.PL, FZ.PL)
        );

        // t_in : P_R + P_st -> P_l
        PetriTransition t_in = new PetriTransition(pn); t_in.TransitionName = "t_in";
        t_in.InputPlaceName.add("P_R"); t_in.InputPlaceName.add("P_st");
        Condition c1 = new Condition(t_in, "P_R", TransitionCondition.NotNull);
        Condition c2 = new Condition(t_in, "P_st", TransitionCondition.NotNull);
        c1.SetNextCondition(LogicConnector.AND, c2);
        GuardMapping grdtin = new GuardMapping(); grdtin.condition = c1;
        grdtin.Activations.add(new Activation(t_in, flrsPlus, weighted("P_R", "P_st"), TransitionOperation.FLRS, names("P_l")));
        t_in.GuardMappingList.add(grdtin);
        t_in.Delay = 0;
        pn.Transitions.add(t_in);

        // t_out
        PetriTransition t_out = new PetriTransition(pn); t_out.TransitionName = "t_out";
        t_out.InputPlaceName.add("P_l"); t_out.InputPlaceName.add("P_TL");
        Condition toutCt1 = new Condition(t_out, "P_l", TransitionCondition.NotNull);
        Condition toutCt2 = new Condition(t_out, "P_TL", TransitionCondition.Equal, "green");
        toutCt1.SetNextCondition(LogicConnector.AND, toutCt2);
        GuardMapping grdtout = new GuardMapping(); grdtout.condition = toutCt1;
        grdtout.Activations.add(new Activation(t_out, flrsMove, weighted("P_l"), TransitionOperation.FLRS, names("P_o")));
        grdtout.Activations.add(new Activation(t_out, "P_TL", TransitionOperation.Move, "P_TL"));
        t_out.GuardMappingList.add(grdtout);
        t_out.Delay = 1;
        pn.Transitions.add(t_out);

        // t_send2
        PetriTransition t_send2 = new PetriTransition(pn); t_send2.TransitionName = "t_send2"; t_send2.InputPlaceName.add("P_o");
        GuardMapping grdtsend = new GuardMapping(); grdtsend.condition = new Condition(t_send2, "P_o", TransitionCondition.NotNull);
        grdtsend.Activations.add(new Activation(t_send2, "P_o", TransitionOperation.SendOverNetwork, "P_out"));
        t_send2.GuardMappingList.add(grdtsend);
        t_send2.Delay = 0;
        pn.Transitions.add(t_send2);

        // t_split_exit: imparte P_o2 in P_s1 (AlleyOut) si P_s2 (Pin 2)
        PetriTransition t_split = new PetriTransition(pn); t_split.TransitionName = "t_split_exit";
        t_split.InputPlaceName.add("P_o" + LANE);
        GuardMapping grdsplit = new GuardMapping();
        grdsplit.condition = new Condition(t_split, "P_o" + LANE, TransitionCondition.NotNull);
        grdsplit.Activations.add(new Activation(weighted("P_o" + LANE, "c050"), TransitionOperation.Prod_Fuzzy, "P_s1", t_split));
        grdsplit.Activations.add(new Activation(weighted("P_o" + LANE, "c050"), TransitionOperation.Prod_Fuzzy, "P_s2", t_split));
        t_split.GuardMappingList.add(grdsplit);
        t_split.Delay = 0;
        pn.Transitions.add(t_split);

        // t_send_alley: trimite la AlleyOut (1089)
        PetriTransition t_send_alley = new PetriTransition(pn); t_send_alley.TransitionName = "t_send_alley";
        t_send_alley.InputPlaceName.add("P_s1");
        GuardMapping grdAlley = new GuardMapping();
        grdAlley.condition = new Condition(t_send_alley, "P_s1", TransitionCondition.NotNull);
        grdAlley.Activations.add(new Activation(t_send_alley, "P_s1", TransitionOperation.SendOverNetwork, "P_Exit_Alley"));
        t_send_alley.GuardMappingList.add(grdAlley);
        t_send_alley.Delay = 0;
        pn.Transitions.add(t_send_alley);

        // t_send_pin2: trimite la Pin 2 (1093)
        PetriTransition t_send_pin2 = new PetriTransition(pn); t_send_pin2.TransitionName = "t_send_pin2";
        t_send_pin2.InputPlaceName.add("P_s2");
        GuardMapping grdPin2 = new GuardMapping();
        grdPin2.condition = new Condition(t_send_pin2, "P_s2", TransitionCondition.NotNull);
        grdPin2.Activations.add(new Activation(t_send_pin2, "P_s2", TransitionOperation.SendOverNetwork, "P_Exit_Pin2"));
        t_send_pin2.GuardMappingList.add(grdPin2);
        t_send_pin2.Delay = 0;
        pn.Transitions.add(t_send_pin2);

        return pn;
    }

    public static void main(String[] args) {
        PetriNet pn = buildNet();
        System.out.println("Lane " + LANE + " started \n ------------------------------");
        pn.Delay = 2000;
        PetriNetWindow frame = new PetriNetWindow(false);
        frame.petriNet = pn;
        frame.setVisible(true);
    }
}
