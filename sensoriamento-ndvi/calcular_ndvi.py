"""
Sentinela da Lavoura - Módulo de Sensoriamento Remoto (NDVI)
Calcula o Índice de Vegetação por Diferença Normalizada (NDVI) a partir de
imagens aéreas capturadas por VANT no espectro Infravermelho Próximo (NIR)
e Vermelho Visível (VIS).
"""

import numpy as np
from PIL import Image
import matplotlib.pyplot as plt


def calcular_ndvi(caminho_nir: str, caminho_vis: str, caminho_saida: str = "mapa_ndvi.png") -> dict:
    # Carrega as bandas em escala de cinza e converte para ponto flutuante
    banda_nir = np.asarray(Image.open(caminho_nir).convert("L"), dtype=np.float32)
    banda_vis = np.asarray(Image.open(caminho_vis).convert("L"), dtype=np.float32)

    if banda_nir.shape != banda_vis.shape:
        raise ValueError("As imagens NIR e VIS precisam ter exatamente as mesmas dimensões.")

    # Evita divisão por zero nos pixels totalmente escuros
    denominador = banda_nir + banda_vis
    ndvi = np.where(denominador == 0, 0.0, (banda_nir - banda_vis) / denominador)
    ndvi = np.clip(ndvi, -1.0, 1.0)

    # Gera o mapa visual em falso-cor (Vermelho = estresse hídrico | Verde = alto vigor)
    plt.figure(figsize=(8, 6))
    mapa = plt.imshow(ndvi, cmap="RdYlGn", vmin=-1.0, vmax=1.0)
    plt.colorbar(mapa, label="Índice NDVI (-1 a +1)")
    plt.title("Mapa de Vigor Vegetativo (NDVI) - Sentinela da Lavoura")
    plt.axis("off")
    plt.tight_layout()
    plt.savefig(caminho_saida, dpi=300)
    plt.close()

    return {
        "ndvi_medio": float(np.mean(ndvi)),
        "ndvi_minimo": float(np.min(ndvi)),
        "ndvi_maximo": float(np.max(ndvi)),
        "arquivo_gerado": caminho_saida,
    }


if __name__ == "__main__":
    print("Módulo NDVI pronto. Informe os caminhos das imagens NIR e VIS do voo do VANT.")
    # Exemplo de uso:
    # resultado = calcular_ndvi("voo_nir.tif", "voo_vis.tif", "mapa_ndvi_canteiro.png")
    # print(f"NDVI Médio: {resultado['ndvi_medio']:.2f}")
