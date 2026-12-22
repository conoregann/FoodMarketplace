# Food Marketplace

A Java client-server marketplace over TCP sockets, built for a Distributed Systems module. Several buyers connect to one seller and compete for the same limited stock.

## How it works

- The seller offers one random item at a time (flour, sugar, potato or oil) with 5 to 10 kg in stock. It moves on when the item sells out or its time ends.
- Each buyer gets its own server thread. Purchases use one synchronised method, so two buyers can't buy the same stock.
- Every connected buyer is told when a new item goes on sale or sells out.

| File in `src/marketplace` | Role |
| --- | --- |
| `SellerServer` | Accepts buyers and runs the sales cycle |
| `BuyerHandler` | Serves one buyer on its own thread |
| `Marketplace` | Shared stock, purchases and broadcasts |
| `BuyerClient`, `ServerListener` | Buyer's terminal and incoming messages |
| `Config` | Loads `config.properties` |

## Run

Requires JDK 11+. Run every command from the repository root so `config.properties` is found.

```sh
javac -d out src/marketplace/*.java
java -cp out marketplace.SellerServer
```

Start each buyer in its own terminal:

```sh
java -cp out marketplace.BuyerClient
```

| Command | Effect |
| --- | --- |
| `list` | Show the current item and stock |
| `buy 2` | Try to buy 2 kg |
| `quit` | Disconnect |

Change the host, port or sale length in `config.properties`. The default port is 7896.

[Security](SECURITY.md) · [MIT licence](LICENSE)
