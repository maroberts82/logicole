export class BuyerExpenseCenter {
    public id: string;
    public name: string;
    public description: string;
    public target: number;
    public availableBalance: number;

    constructor(obj?: BuyerExpenseCenter) {
        this.id = obj && obj.id || null;
        this.name = obj && obj.name || null;
        this.description = obj && obj.description || null;
        this.target = obj && obj.target || null;
        this.availableBalance = obj && obj.availableBalance || null;
    }
}
