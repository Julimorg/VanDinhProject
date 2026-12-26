import React, { useState } from 'react';
import { Box, Typography, IconButton, Chip } from '@mui/material';
import {
  ShoppingCart,
  Visibility,
  FavoriteBorder,
  Favorite,
} from '@mui/icons-material';
import type { IGetProductNewArrival } from '../../../Interface/Product/IGetProductNewArrival';

interface ProductCardNewArrivalProps {
  product: IGetProductNewArrival[0];
  onViewDetail: (id: string) => void;
}

const ProductCardNewArrival: React.FC<ProductCardNewArrivalProps> = ({
  product,
  onViewDetail,
}) => {
  const [isHovered, setIsHovered] = useState(false);
  const [isWished, setIsWished] = useState(false);

  const mainImage = product.productImage?.[0] || 'https://via.placeholder.com/300x300?text=No+Image';
  const formatPrice = (price: number) => price.toLocaleString('vi-VN') + ' ₫';

  return (
    <Box
      onMouseEnter={() => setIsHovered(true)}
      onMouseLeave={() => setIsHovered(false)}
      sx={{
        bgcolor: 'white',
        border: '1px solid',
        borderColor: isHovered ? '#a8a29e' : '#e7e5e4',
        display: 'flex',
        flexDirection: 'column',
        overflow: 'hidden',
        transition: 'all 0.25s ease',
        boxShadow: isHovered ? '0 8px 24px rgba(0,0,0,0.1)' : 'none',
        transform: isHovered ? 'translateY(-2px)' : 'none',
        height: '100%',
      }}
    >
      {/* Image */}
      <Box sx={{ position: 'relative', overflow: 'hidden', aspectRatio: '1/1', bgcolor: '#fafaf9' }}>
        <Box
          component="img"
          src={mainImage}
          alt={product.productName}
          sx={{
            width: '100%', height: '100%', objectFit: 'cover',
            transition: 'transform 0.6s ease',
            transform: isHovered ? 'scale(1.06)' : 'scale(1)',
          }}
        />

        {/* Badges */}
        <Box sx={{ position: 'absolute', top: 6, left: 6, display: 'flex', flexDirection: 'column', gap: 0.5 }}>
          <Chip label="MỚI" size="small" sx={{
            bgcolor: '#f59e0b', color: '#1c1917', fontWeight: 800,
            fontSize: '0.55rem', letterSpacing: '0.12em', height: 16,
            borderRadius: 0, '& .MuiChip-label': { px: 0.75 },
          }} />
        </Box>

        {/* Wishlist */}
        <IconButton
          size="small"
          onClick={() => setIsWished(v => !v)}
          sx={{
            position: 'absolute', top: 4, right: 4,
            bgcolor: 'rgba(255,255,255,0.85)', borderRadius: 0,
            width: 26, height: 26,
            opacity: isHovered ? 1 : 0, transition: 'opacity 0.2s',
            '&:hover': { bgcolor: '#fff5f5' },
          }}
        >
          {isWished
            ? <Favorite sx={{ fontSize: '0.75rem', color: '#ef4444' }} />
            : <FavoriteBorder sx={{ fontSize: '0.75rem', color: '#78716c' }} />
          }
        </IconButton>

        {/* Quick view */}
        <Box
          onClick={() => onViewDetail(product.productId)}
          sx={{
            position: 'absolute', inset: 'auto 0 0 0',
            bgcolor: 'rgba(28,25,23,0.85)', py: 0.75,
            display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 0.5,
            opacity: isHovered ? 1 : 0,
            transform: isHovered ? 'translateY(0)' : 'translateY(100%)',
            transition: 'all 0.25s ease', cursor: 'pointer',
          }}
        >
          <Visibility sx={{ fontSize: '0.7rem', color: 'white' }} />
          <Typography variant="caption" sx={{
            color: 'white', fontWeight: 700, letterSpacing: '0.12em',
            textTransform: 'uppercase', fontSize: '0.6rem',
          }}>
            Xem chi tiết
          </Typography>
        </Box>
      </Box>

      {/* Info */}
      <Box sx={{ display: 'flex', flexDirection: 'column', flexGrow: 1, p: 1.25, gap: 0.75 }}>

        {/* Name */}
        <Typography sx={{
          fontWeight: 700, color: '#1c1917', lineHeight: 1.3, fontSize: '0.75rem',
          display: '-webkit-box', WebkitLineClamp: 2, WebkitBoxOrient: 'vertical', overflow: 'hidden',
        }}>
          {product.productName}
        </Typography>

        {/* Supplier & category */}
        <Box sx={{ display: 'flex', justifyContent: 'space-between' }}>
          <Typography sx={{ color: '#a8a29e', fontSize: '0.6rem' }} noWrap>
            {product.supplierName}
          </Typography>
          <Typography sx={{ color: '#a8a29e', fontSize: '0.6rem' }} noWrap>
            {product.categoryName}
          </Typography>
        </Box>

        <Box sx={{ height: '1px', bgcolor: '#f5f5f4' }} />

        {/* Price */}
        <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
          <Typography sx={{ color: '#a8a29e', fontSize: '0.55rem', fontWeight: 600 }}>
            Từ
          </Typography>
          <Typography sx={{ fontWeight: 900, color: '#1c1917', fontSize: '0.85rem', lineHeight: 1 }}>
            {formatPrice(product.minPrice)}
          </Typography>
        </Box>

        {/* Buttons */}
        <Box sx={{ display: 'flex', gap: 0.75, mt: 'auto' }}>
          <Box component="button" onClick={() => onViewDetail(product.productId)}
            sx={{
              flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'center',
              py: 0.75, border: '1px solid #e7e5e4', bgcolor: 'transparent', cursor: 'pointer',
              transition: 'all 0.2s', '&:hover': { borderColor: '#78716c' },
            }}
          >
            <Visibility sx={{ fontSize: '0.7rem', color: '#78716c' }} />
          </Box>

          <Box component="button" onClick={() => onViewDetail(product.productId)}
            sx={{
              flex: 3, display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 0.5,
              py: 0.75, border: 'none', bgcolor: '#1c1917', cursor: 'pointer',
              transition: 'all 0.2s', '&:hover': { bgcolor: '#f59e0b' },
            }}
          >
            <ShoppingCart sx={{ fontSize: '0.7rem', color: 'white' }} />
            <Typography sx={{
              fontWeight: 700, fontSize: '0.6rem', letterSpacing: '0.06em',
              textTransform: 'uppercase', color: 'white',
            }}>
              Chọn mua
            </Typography>
          </Box>
        </Box>
      </Box>
    </Box>
  );
};

export default ProductCardNewArrival;
