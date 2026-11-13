package UVS_Fuzzy;

import java.util.ArrayList;

import Components.Activation;
import Components.Condition;
import Components.GuardMapping;
import Components.PetriNet;
import Components.PetriNetWindow;
import Components.PetriTransition;
import DataObjects.DataFuzzy;
import DataObjects.DataString;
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

/**
 * Lane model + Exit lane model pentru banda 4
 *
 * Porturi: Lane 4 asculta pe 1084, Intersection asculta pe 1080.
 * Flux: P_i -> t_in -> P_l -> t_out (doar cand P_TL e green) -> P_o
 *       -> t_send2 -> P_out (retea catre Intersection, locatia P_I4)
 * Exit: Intersection trimite in P_o4 -> t_1 -> P_Exit4
 */
public class Lane4 {

    static final int LANE = 4;

    // Lista cu o singura locatie + pondere 1 (formatul cerut de FLRS)
    private static ArrayList<PlaceNameWithWeight> weighted(String place) {
        ArrayList<PlaceNameWithWeight> list = new ArrayList<>();
        list.add(new PlaceNameWithWeight(place, 1F));
        return list;
    }

    // Lista de nume de locatii (formatul cerut pentru iesirea FLRS)
    private static ArrayList<String> names(String place) {
        ArrayList<String> list = new ArrayList<>();
        list.add(place);
        return list;
    }

    // Construieste reteaua; separat de main ca sa poata fi testata fara fereastra
    public static PetriNet buildNet() {

        PetriNet pn = new PetriNet();
        pn.PetriNetName = "Lane " + LANE;
        pn.NetworkPort = 1080 + LANE;
        DataFuzzy green = new DataFuzzy();
        green.SetName("green");
        green.SetValue(new Fuzzy(0.0F));
        green.Printable = false;
        pn.ConstantPlaceList.add(green);

        // Locatii
        // P_i : flux de intrare (valori trimise din GUIs/InputFuzzy)
        DataFuzzy p_i = new DataFuzzy();
        p_i.SetName("P_i");
        pn.PlaceList.add(p_i);

        // P_l : banda propriu-zisa
        DataFuzzy p_l = new DataFuzzy();
        p_l.SetName("P_l");
        pn.PlaceList.add(p_l);

        // P_TL : culoarea semaforului (vine de la controller / InputFuzzy)
        DataFuzzy p_tl = new DataFuzzy(); // Schimbat din DataFuzzy
        p_tl.SetName("P_TL");
        pn.PlaceList.add(p_tl);

        // P_o : fluxul care a trecut de semafor
        DataFuzzy p_o = new DataFuzzy();
        p_o.SetName("P_o");
        pn.PlaceList.add(p_o);

        // P_out : DataTransfer catre Intersection (port 1080, locatia P_I<lane>)
        DataTransfer p_out = new DataTransfer();
        p_out.SetName("P_out");
        p_out.Value = new TransferOperation("localhost", "1080", "P_I" + LANE);
        pn.PlaceList.add(p_out);

        // Exit lane: P_o<lane> primeste din Intersection, P_Exit<lane> e iesirea
        DataFuzzy p_o_exit = new DataFuzzy();
        p_o_exit.SetName("P_o" + LANE);
        pn.PlaceList.add(p_o_exit);

        DataFuzzy p_exit = new DataFuzzy();
        p_exit.SetName("P_Exit" + LANE);
        pn.PlaceList.add(p_exit);

        // FLRS Move
        // xin {NL, NM, ZR, PM, PL} -> xout {NL, NM, ZR, PM, PL} (identitate)
        FLRS flrsMove = new FLRS(
                new FV(FZ.NL),
                new FV(FZ.NM),
                new FV(FZ.ZR),
                new FV(FZ.PM),
                new FV(FZ.PL));

        // Tranzitii

        // t_in : P_i -> P_l (FLRS Move)
        PetriTransition t_in = new PetriTransition(pn);
        t_in.TransitionName = "t_in";
        t_in.InputPlaceName.add("P_i");

        Condition tinCt1 = new Condition(t_in, "P_i", TransitionCondition.NotNull);
        GuardMapping grdtin = new GuardMapping();
        grdtin.condition = tinCt1;
        grdtin.Activations.add(new Activation(t_in, flrsMove, weighted("P_i"),
                TransitionOperation.FLRS, names("P_l")));
        t_in.GuardMappingList.add(grdtin);
        t_in.Delay = 0;
        pn.Transitions.add(t_in);

        // t_out : P_l + P_TL (doar cand P_TL == green) -> P_o
        PetriTransition t_out = new PetriTransition(pn);
        t_out.TransitionName = "t_out";
        t_out.InputPlaceName.add("P_l");
        t_out.InputPlaceName.add("P_TL");

        Condition toutCt1 = new Condition(t_out, "P_l", TransitionCondition.NotNull);
        Condition toutCt2 = new Condition(t_out, "P_TL", TransitionCondition.Equal, "green");
        toutCt1.SetNextCondition(LogicConnector.AND, toutCt2);

        GuardMapping grdtout = new GuardMapping();
        grdtout.condition = toutCt1;
        // masinile trec: P_l -> P_o
        grdtout.Activations.add(new Activation(t_out, flrsMove, weighted("P_l"),
                TransitionOperation.FLRS, names("P_o")));
        // semaforul ramane aprins: P_TL Move P_TL (altfel tokenul ar fi consumat)
        grdtout.Activations.add(new Activation(t_out, "P_TL", TransitionOperation.Move, "P_TL"));
        t_out.GuardMappingList.add(grdtout);
        t_out.Delay = 1;
        pn.Transitions.add(t_out);

        // t_send2 : P_o -> P_out (trimite prin retea catre Intersection)
        PetriTransition t_send2 = new PetriTransition(pn);
        t_send2.TransitionName = "t_send2";
        t_send2.InputPlaceName.add("P_o");

        Condition tsendCt1 = new Condition(t_send2, "P_o", TransitionCondition.NotNull);
        GuardMapping grdtsend = new GuardMapping();
        grdtsend.condition = tsendCt1;
        grdtsend.Activations.add(new Activation(t_send2, "P_o",
                TransitionOperation.SendOverNetwork, "P_out"));
        t_send2.GuardMappingList.add(grdtsend);
        t_send2.Delay = 0;
        pn.Transitions.add(t_send2);

        // t_1 (Exit lane) : P_o<lane> -> P_Exit<lane> (FLRS Move)
        PetriTransition t_exit = new PetriTransition(pn);
        t_exit.TransitionName = "t_1";
        t_exit.InputPlaceName.add("P_o" + LANE);

        Condition texitCt1 = new Condition(t_exit, "P_o" + LANE, TransitionCondition.NotNull);
        GuardMapping grdtexit = new GuardMapping();
        grdtexit.condition = texitCt1;
        grdtexit.Activations.add(new Activation(t_exit, flrsMove, weighted("P_o" + LANE),
                TransitionOperation.FLRS, names("P_Exit" + LANE)));
        t_exit.GuardMappingList.add(grdtexit);
        t_exit.Delay = 0;
        pn.Transitions.add(t_exit);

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
