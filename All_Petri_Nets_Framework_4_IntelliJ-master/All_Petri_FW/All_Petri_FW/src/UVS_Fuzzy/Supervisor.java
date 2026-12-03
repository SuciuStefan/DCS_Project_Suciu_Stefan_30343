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
import DataOnly.Fuzzy;
import DataOnly.TransferOperation;
import Enumerations.LogicConnector;
import Enumerations.TransitionCondition;
import Enumerations.TransitionOperation;

public class Supervisor {

    public static void main(String[] args) {
        PetriNet pn = new PetriNet();
        pn.PetriNetName = "OETPN Supervisor";
        pn.SetName("OETPN Supervisor");
        pn.NetworkPort = 1088;

        // Constante Integer pentru Duratele de Verde (2, 4, 5, 6, 8 secunde)
        DataInteger v2 = new DataInteger(); v2.SetName("v2"); v2.SetValue(2);  pn.ConstantPlaceList.add(v2);
        DataInteger v4 = new DataInteger(); v4.SetName("v4"); v4.SetValue(4);  pn.ConstantPlaceList.add(v4);
        DataInteger v5 = new DataInteger(); v5.SetName("v5"); v5.SetValue(5);  pn.ConstantPlaceList.add(v5);
        DataInteger v6 = new DataInteger(); v6.SetName("v6"); v6.SetValue(6);  pn.ConstantPlaceList.add(v6);
        DataInteger v8 = new DataInteger(); v8.SetName("v8"); v8.SetValue(8);  pn.ConstantPlaceList.add(v8);

        // Constanta Fuzzy PL (1.0F) pentru nivelul de aglomerare (Traffic Jam)
        DataFuzzy pl = new DataFuzzy();
        pl.SetName("PL");
        pl.SetValue(new Fuzzy(1.0F));
        pn.ConstantPlaceList.add(pl);

        // Locații de Intrare (Starea aglomerării benzilor f1..f4)
        // Starea inițială default: fără aglomerare (0.0F)
        DataFuzzy f1 = new DataFuzzy(); f1.SetName("f1"); f1.SetValue(new Fuzzy(0.0F)); pn.PlaceList.add(f1);
        DataFuzzy f2 = new DataFuzzy(); f2.SetName("f2"); f2.SetValue(new Fuzzy(0.0F)); pn.PlaceList.add(f2);
        DataFuzzy f3 = new DataFuzzy(); f3.SetName("f3"); f3.SetValue(new Fuzzy(0.0F)); pn.PlaceList.add(f3);
        DataFuzzy f4 = new DataFuzzy(); f4.SetName("f4"); f4.SetValue(new Fuzzy(0.0F)); pn.PlaceList.add(f4);

        // Locații Intermediare de Calcul (d1..d4)
        DataInteger d1 = new DataInteger(); d1.SetName("d1"); pn.PlaceList.add(d1);
        DataInteger d2 = new DataInteger(); d2.SetName("d2"); pn.PlaceList.add(d2);
        DataInteger d3 = new DataInteger(); d3.SetName("d3"); pn.PlaceList.add(d3);
        DataInteger d4 = new DataInteger(); d4.SetName("d4"); pn.PlaceList.add(d4);

        // Locații Ieșire Rețea (Trimit duratele d1..d4 către Controller4F la portul 1085)
        DataTransfer op1 = new DataTransfer(); op1.SetName("op1"); op1.Value = new TransferOperation("localhost", "1085", "d1"); pn.PlaceList.add(op1);
        DataTransfer op2 = new DataTransfer(); op2.SetName("op2"); op2.Value = new TransferOperation("localhost", "1085", "d2"); pn.PlaceList.add(op2);
        DataTransfer op3 = new DataTransfer(); op3.SetName("op3"); op3.Value = new TransferOperation("localhost", "1085", "d3"); pn.PlaceList.add(op3);
        DataTransfer op4 = new DataTransfer(); op4.SetName("op4"); op4.Value = new TransferOperation("localhost", "1085", "d4"); pn.PlaceList.add(op4);

        // Tranziția Principală de Evaluare (t_eval)
        PetriTransition tEval = new PetriTransition(pn);
        tEval.TransitionName = "t_eval";
        tEval.InputPlaceName.add("f1");
        tEval.InputPlaceName.add("f2");
        tEval.InputPlaceName.add("f3");
        tEval.InputPlaceName.add("f4");
        tEval.Delay = 0;

        // --- MATRICEA DE REGULI A SUPRAVEGHETOAREI (16 Scenarii) ---

        // 0. Fără aglomerare (5, 5, 5, 5)
        addSupervisorRule(tEval, false, false, false, false, "v5", "v5", "v5", "v5");

        // 1. O singură bandă aglomerată (8 sec pe banda aglomerată, 4 sec pe celelalte)
        addSupervisorRule(tEval, true,  false, false, false, "v8", "v4", "v4", "v4");
        addSupervisorRule(tEval, false, true,  false, false, "v4", "v8", "v4", "v4");
        addSupervisorRule(tEval, false, false, true,  false, "v4", "v4", "v8", "v4");
        addSupervisorRule(tEval, false, false, false, true,  "v4", "v4", "v4", "v8");

        // 2. Două benzi aglomerate (6 sec pe cele aglomerate, 4 sec pe celelalte)
        addSupervisorRule(tEval, true,  true,  false, false, "v6", "v6", "v4", "v4");
        addSupervisorRule(tEval, false, true,  true,  false, "v4", "v6", "v6", "v4");
        addSupervisorRule(tEval, false, false, true,  true,  "v4", "v4", "v6", "v6");
        addSupervisorRule(tEval, true,  false, false, true,  "v6", "v4", "v4", "v6");
        addSupervisorRule(tEval, true,  false, true,  false, "v6", "v4", "v6", "v4");
        addSupervisorRule(tEval, false, true,  false, true,  "v4", "v6", "v4", "v6");

        // 3. Trei benzi aglomerate (6 sec pe cele aglomerate, 2 sec pe cea liberă)
        addSupervisorRule(tEval, true,  true,  true,  false, "v6", "v6", "v6", "v2");
        addSupervisorRule(tEval, true,  true,  false, true,  "v6", "v6", "v2", "v6");
        addSupervisorRule(tEval, true,  false, true,  true,  "v6", "v2", "v6", "v6");
        addSupervisorRule(tEval, false, true,  true,  true,  "v2", "v6", "v6", "v6");

        // 4. Toate benzile aglomerate (5, 5, 5, 5)
        addSupervisorRule(tEval, true,  true,  true,  true,  "v5", "v5", "v5", "v5");

        pn.Transitions.add(tEval);

        // --- TRANZIȚIILE DE TRIMITERE PRIN REȚEA (t1..t4) ---
        // t1: Trimite d1 la op1
        PetriTransition t1 = new PetriTransition(pn);
        t1.TransitionName = "t1";
        t1.InputPlaceName.add("d1");
        GuardMapping grd1 = new GuardMapping();
        grd1.condition = new Condition(t1, "d1", TransitionCondition.NotNull);
        grd1.Activations.add(new Activation(t1, "d1", TransitionOperation.SendOverNetwork, "op1"));
        grd1.Activations.add(new Activation(t1, "", TransitionOperation.MakeNull, "d1"));
        t1.GuardMappingList.add(grd1);
        t1.Delay = 0;
        pn.Transitions.add(t1);

        // t2: Trimite d2 la op2
        PetriTransition t2 = new PetriTransition(pn);
        t2.TransitionName = "t2";
        t2.InputPlaceName.add("d2");
        GuardMapping grd2 = new GuardMapping();
        grd2.condition = new Condition(t2, "d2", TransitionCondition.NotNull);
        grd2.Activations.add(new Activation(t2, "d2", TransitionOperation.SendOverNetwork, "op2"));
        grd2.Activations.add(new Activation(t2, "", TransitionOperation.MakeNull, "d2"));
        t2.GuardMappingList.add(grd2);
        t2.Delay = 0;
        pn.Transitions.add(t2);

        // t3: Trimite d3 la op3
        PetriTransition t3 = new PetriTransition(pn);
        t3.TransitionName = "t3";
        t3.InputPlaceName.add("d3");
        GuardMapping grd3 = new GuardMapping();
        grd3.condition = new Condition(t3, "d3", TransitionCondition.NotNull);
        grd3.Activations.add(new Activation(t3, "d3", TransitionOperation.SendOverNetwork, "op3"));
        grd3.Activations.add(new Activation(t3, "", TransitionOperation.MakeNull, "d3"));
        t3.GuardMappingList.add(grd3);
        t3.Delay = 0;
        pn.Transitions.add(t3);

        // t4: Trimite d4 la op4
        PetriTransition t4 = new PetriTransition(pn);
        t4.TransitionName = "t4";
        t4.InputPlaceName.add("d4");
        GuardMapping grd4 = new GuardMapping();
        grd4.condition = new Condition(t4, "d4", TransitionCondition.NotNull);
        grd4.Activations.add(new Activation(t4, "d4", TransitionOperation.SendOverNetwork, "op4"));
        grd4.Activations.add(new Activation(t4, "", TransitionOperation.MakeNull, "d4"));
        t4.GuardMappingList.add(grd4);
        t4.Delay = 0;
        pn.Transitions.add(t4);

        System.out.println("OETPN Supervisor started \n ------------------------------");
        pn.Delay = 1000;

        PetriNetWindow frame = new PetriNetWindow(false);
        frame.petriNet = pn;
        frame.setVisible(true);
    }

    // Metodă ajutătoare pentru generarea regulilor de supraveghere
    private static void addSupervisorRule(PetriTransition t, boolean f1Jam, boolean f2Jam, boolean f3Jam, boolean f4Jam,
                                          String d1Val, String d2Val, String d3Val, String d4Val) {
        Condition c1 = new Condition(t, "f1", f1Jam ? TransitionCondition.Equal : TransitionCondition.NotEqual, "PL");
        Condition c2 = new Condition(t, "f2", f2Jam ? TransitionCondition.Equal : TransitionCondition.NotEqual, "PL");
        Condition c3 = new Condition(t, "f3", f3Jam ? TransitionCondition.Equal : TransitionCondition.NotEqual, "PL");
        Condition c4 = new Condition(t, "f4", f4Jam ? TransitionCondition.Equal : TransitionCondition.NotEqual, "PL");

        c1.SetNextCondition(LogicConnector.AND, c2);
        c2.SetNextCondition(LogicConnector.AND, c3);
        c3.SetNextCondition(LogicConnector.AND, c4);

        GuardMapping grd = new GuardMapping();
        grd.condition = c1;

        // Atribuirea duratelor calculate către d1..d4
        grd.Activations.add(new Activation(t, d1Val, TransitionOperation.Copy, "d1"));
        grd.Activations.add(new Activation(t, d2Val, TransitionOperation.Copy, "d2"));
        grd.Activations.add(new Activation(t, d3Val, TransitionOperation.Copy, "d3"));
        grd.Activations.add(new Activation(t, d4Val, TransitionOperation.Copy, "d4"));

        // Păstrarea stărilor f1..f4 active în rețea
        grd.Activations.add(new Activation(t, "f1", TransitionOperation.Move, "f1"));
        grd.Activations.add(new Activation(t, "f2", TransitionOperation.Move, "f2"));
        grd.Activations.add(new Activation(t, "f3", TransitionOperation.Move, "f3"));
        grd.Activations.add(new Activation(t, "f4", TransitionOperation.Move, "f4"));

        t.GuardMappingList.add(grd);
    }
}