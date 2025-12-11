export class UpdateSeller {
    public name: string;
    public sellerType: string;
    public selected: boolean;

    constructor(sellerName: string, sellerType: string, selectState: boolean) {
        this.name = sellerName;
        this.sellerType = sellerType;
        this.selected = selectState;
    }
}
