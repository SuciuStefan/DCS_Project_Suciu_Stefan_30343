package UVS_Fuzzy;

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

public class Supervisor3 {

    public static void main(String[] args) {
        PetriNet pn = new PetriNet();
        pn.PetriNetName = "OETPN Supervisor 3 (Pin 2)";
        pn.SetName("OETPN Supervisor 3");
        pn.NetworkPort = 1098;

        DataInteger v3 = new DataInteger(); v3.SetName("v3"); v3.SetValue(3); pn.ConstantPlaceList.add(v3);
        DataInteger v4 = new DataInteger(); v4.SetName("v4"); v4.SetValue(4); pn.ConstantPlaceList.add(v4);
        DataInteger v5 = new DataInteger(); v5.SetName("v5"); v5.SetValue(5); pn.ConstantPlaceList.add(v5);
        DataInteger v6 = new DataInteger(); v6.SetName("v6"); v6.SetValue(6); pn.ConstantPlaceList.add(v6);
        DataInteger v7 = new DataInteger(); v7.SetName("v7"); v7.SetValue(7); pn.ConstantPlaceList.add(v7);

        DataFuzzy pl = new DataFuzzy(); pl.SetName("PL"); pl.SetValue(new Fuzzy(1.0F)); pn.ConstantPlaceList.add(pl);

        DataFuzzy f1 = new DataFuzzy(); f1.SetName("f1"); f1.SetValue(new Fuzzy(0.0F)); pn.PlaceList.add(f1);
        DataFuzzy f2 = new DataFuzzy(); f2.SetName("f2"); f2.SetValue(new Fuzzy(0.0F)); pn.PlaceList.add(f2);
        DataFuzzy f3 = new DataFuzzy(); f3.SetName("f3"); f3.SetValue(new Fuzzy(0.0F)); pn.PlaceList.add(f3);

        DataInteger d1 = new DataInteger(); d1.SetName("d1"); pn.PlaceList.add(d1);
        DataInteger d2 = new DataInteger(); d2.SetName("d2"); pn.PlaceList.add(d2);
        DataInteger d3 = new DataInteger(); d3.SetName("d3"); pn.PlaceList.add(d3);

        DataTransfer op1 = new DataTransfer(); op1.SetName("op1"); op1.Value = new TransferOperation("localhost", "1095", "d1"); pn.PlaceList.add(op1);
        DataTransfer op2 = new DataTransfer(); op2.SetName("op2"); op2.Value = new TransferOperation("localhost", "1095", "d2"); pn.PlaceList.add(op2);
        DataTransfer op3 = new DataTransfer(); op3.SetName("op3"); op3.Value = new TransferOperation("localhost", "1095", "d3"); pn.PlaceList.add(op3);

        PetriTransition tEval = new PetriTransition(pn);
        tEval.TransitionName = "t_eval";
        tEval.InputPlaceName.add("f1");
        tEval.InputPlaceName.add("f2");
        tEval.InputPlaceName.add("f3");
        tEval.Delay = 0;

        // 9 subgarzi (total verde = 15s)
        addRule(tEval, false, false, false, "v5", "v5", "v5"); // 1. Fara aglomerare
        addRule(tEval, true,  false, false, "v7", "v4", "v4"); // 2. f1 blocat
        addRule(tEval, false, true,  false, "v4", "v7", "v4"); // 3. f2 blocat
        addRule(tEval, false, false, true,  "v4", "v4", "v7"); // 4. f3 blocat
        addRule(tEval, true,  true,  false, "v6", "v6", "v3"); // 5. f1, f2 blocate
        addRule(tEval, false, true,  true,  "v3", "v6", "v6"); // 6. f2, f3 blocate
        addRule(tEval, true,  false, true,  "v6", "v3", "v6"); // 7. f1, f3 blocate
        addRule(tEval, true,  true,  true,  "v5", "v5", "v5"); // 8. Toate blocate

        // 9. Subgarda default (fallback)
        Condition cf1 = new Condition(tEval, "f1", TransitionCondition.NotNull);
        Condition cf2 = new Condition(tEval, "f2", TransitionCondition.NotNull);
        Condition cf3 = new Condition(tEval, "f3", TransitionCondition.NotNull);
        cf1.SetNextCondition(LogicConnector.AND, cf2);
        cf2.SetNextCondition(LogicConnector.AND, cf3);
        GuardMapping grd9 = new GuardMapping();
        grd9.condition = cf1;
        grd9.Activations.add(new Activation(tEval, "v5", TransitionOperation.Copy, "d1"));
        grd9.Activations.add(new Activation(tEval, "v5", TransitionOperation.Copy, "d2"));
        grd9.Activations.add(new Activation(tEval, "v5", TransitionOperation.Copy, "d3"));
        grd9.Activations.add(new Activation(tEval, "f1", TransitionOperation.Move, "f1"));
        grd9.Activations.add(new Activation(tEval, "f2", TransitionOperation.Move, "f2"));
        grd9.Activations.add(new Activation(tEval, "f3", TransitionOperation.Move, "f3"));
        tEval.GuardMappingList.add(grd9);

        pn.Transitions.add(tEval);

        addSendTransition(pn, "t1", "d1", "op1");
        addSendTransition(pn, "t2", "d2", "op2");
        addSendTransition(pn, "t3", "d3", "op3");

        System.out.println("OETPN Supervisor 3 started \n ------------------------------");
        pn.Delay = 1000;
        PetriNetWindow frame = new PetriNetWindow(false); frame.petriNet = pn; frame.setVisible(true);
    }

    private static void addRule(PetriTransition t, boolean f1Jam, boolean f2Jam, boolean f3Jam,
                                String d1Val, String d2Val, String d3Val) {
        Condition c1 = new Condition(t, "f1", f1Jam ? TransitionCondition.Equal : TransitionCondition.NotEqual, "PL");
        Condition c2 = new Condition(t, "f2", f2Jam ? TransitionCondition.Equal : TransitionCondition.NotEqual, "PL");
        Condition c3 = new Condition(t, "f3", f3Jam ? TransitionCondition.Equal : TransitionCondition.NotEqual, "PL");
        c1.SetNextCondition(LogicConnector.AND, c2);
        c2.SetNextCondition(LogicConnector.AND, c3);

        GuardMapping grd = new GuardMapping();
        grd.condition = c1;
        grd.Activations.add(new Activation(t, d1Val, TransitionOperation.Copy, "d1"));
        grd.Activations.add(new Activation(t, d2Val, TransitionOperation.Copy, "d2"));
        grd.Activations.add(new Activation(t, d3Val, TransitionOperation.Copy, "d3"));
        grd.Activations.add(new Activation(t, "f1", TransitionOperation.Move, "f1"));
        grd.Activations.add(new Activation(t, "f2", TransitionOperation.Move, "f2"));
        grd.Activations.add(new Activation(t, "f3", TransitionOperation.Move, "f3"));
        t.GuardMappingList.add(grd);
    }

    private static void addSendTransition(PetriNet pn, String name, String dPlace, String opPlace) {
        PetriTransition t = new PetriTransition(pn);
        t.TransitionName = name;
        t.InputPlaceName.add(dPlace);
        GuardMapping grd = new GuardMapping();
        grd.condition = new Condition(t, dPlace, TransitionCondition.NotNull);
        grd.Activations.add(new Activation(t, dPlace, TransitionOperation.SendOverNetwork, opPlace));
        grd.Activations.add(new Activation(t, "", TransitionOperation.MakeNull, dPlace));
        t.GuardMappingList.add(grd);
        t.Delay = 0;
        pn.Transitions.add(t);
    }
}
