package ua.ztu.mapz.delivery.domain;

/** Події діаграми станів курʼєра (Лаб. 5); назви методів класу Courier відповідають подіям. */
public enum CourierEvent {
    START_SHIFT,      // увійтиНаЗміну()
    DISMISS,          // звільнити()
    OFFER_ARRIVED,    // пропозиціяНадійшла(з)
    REJECT,           // відхилив()
    ACCEPT,           // прийняв() [є вільний час]
    PICK_UP,          // забравЗамовлення()
    DEPART,           // вирушив()
    DELIVER,          // доставив()
    END_SHIFT,        // завершитиЗміну()
    TAKE_BREAK,       // взятиПерерву()
    RETURN_FROM_BREAK,// повернутисяЗПерерви()
    UPDATE_GPS        // оновитиGPS() — внутрішній перехід
}
