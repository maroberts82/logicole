export class OfferAggregationBucket {
    public key: string;
    public doc_count: number;

    constructor(obj?: any);
    constructor(obj: OfferAggregationBucket){
        this.key = obj && obj.key || null;
        this.doc_count = obj && obj.doc_count || null;
    }
}
